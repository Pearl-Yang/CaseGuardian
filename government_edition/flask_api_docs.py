# -*- coding: utf-8 -*-
"""
JianGuanJia Legal Platform - Flask API Documentation Server
Interactive API Documentation with testing capabilities
"""

from flask import Flask, render_template, jsonify, request, send_from_directory
from flask_cors import CORS
import json
import os
from pathlib import Path
from datetime import datetime
import re
from typing import List, Dict, Optional, Any
from dataclasses import dataclass, field, asdict
import html

app = Flask(__name__,
    template_folder='templates',
    static_folder='static'
)
CORS(app)

# Project paths
PROJECT_ROOT = Path(__file__).parent
CONTROLLER_DIR = PROJECT_ROOT / "backend" / "src" / "main" / "java" / "com" / "legal" / "government" / "controller"
API_DOCS_DIR = PROJECT_ROOT / "api_docs"
STATIC_DIR = PROJECT_ROOT / "static"

# Ensure directories exist
STATIC_DIR.mkdir(exist_ok=True)


# ==================== Data Models ====================

@dataclass
class ApiParameter:
    name: str
    param_type: str
    required: bool
    description: str
    default_value: Optional[str] = None


@dataclass
class ApiEndpoint:
    method: str
    path: str
    full_path: str
    summary: str
    description: str
    parameters: List[ApiParameter] = field(default_factory=list)
    request_body: Optional[str] = None
    response_type: str = "JSON"
    permissions: List[str] = field(default_factory=list)
    controller: str = ""
    request_example: Optional[str] = None
    response_example: Optional[str] = None


@dataclass
class ApiController:
    name: str
    path: str
    description: str
    endpoints: List[ApiEndpoint] = field(default_factory=list)
    tags: str = ""
    icon: str = "fa-cube"


# ==================== Java Parser ====================

def parse_java_doc(comment: str) -> tuple:
    """Parse JavaDoc comment into summary and description"""
    if not comment:
        return "", ""
    lines = []
    for line in comment.split('\n'):
        line = line.strip().lstrip('*').strip()
        if line and not line.startswith('@'):
            lines.append(line)
    if not lines:
        return "", ""
    description = " ".join(lines)
    summary = lines[0][:60] + ("..." if len(lines[0]) > 60 else "")
    return summary, description


def extract_parameters(params_text: str) -> tuple:
    """Extract parameters from method signature"""
    parameters = []
    request_body_type = None
    
    if not params_text.strip():
        return parameters, request_body_type
    
    depth = 0
    param_items = []
    current = ""
    for ch in params_text:
        if ch in '<([':
            depth += 1
            current += ch
        elif ch in '>)]':
            depth -= 1
            current += ch
        elif ch == ',' and depth == 0:
            param_items.append(current.strip())
            current = ""
        else:
            current += ch
    if current.strip():
        param_items.append(current.strip())
    
    for item in param_items:
        item = item.strip()
        if not item:
            continue
        
        has_body = '@RequestBody' in item
        required = 'required = false' not in item and 'required=false' not in item
        
        default_value = None
        dv_match = re.search(r'defaultValue\s*=\s*["\']?([^"\')\s,]+)', item)
        if dv_match:
            default_value = dv_match.group(1)
        
        clean_item = re.sub(r'@\w+(?:\([^)]*\))?', '', item).strip()
        match = re.match(r'([\w<>,.\s]+?)\s+(\w+)\s*$', clean_item)
        if match:
            param_type = match.group(1).strip()
            param_name = match.group(2).strip()
            
            if param_name:
                desc = param_name
                if has_body:
                    desc = "Request Body"
                    request_body_type = param_type
                
                parameters.append(ApiParameter(
                    name=param_name,
                    param_type=param_type,
                    required=required,
                    description=desc,
                    default_value=default_value
                ))
    
    return parameters, request_body_type


def get_icon_for_tag(tag: str) -> str:
    """Get icon class for controller tag"""
    icons = {
        'Auth': 'fa-lock', 'User': 'fa-user', 'Case': 'fa-briefcase',
        'TimeLimit': 'fa-clock', 'Assessment': 'fa-chart-bar', 'Summary': 'fa-file-alt',
        'Indicator': 'fa-tasks', 'Document': 'fa-file', 'Dashboard': 'fa-desktop',
        'AIAssistant': 'fa-robot', 'CardFill': 'fa-clipboard-list', 'Todo': 'fa-check-circle',
        'Evaluation': 'fa-clipboard-check', 'FrequentIssue': 'fa-exclamation-triangle',
        'DataCockpit': 'fa-chart-pie', 'Message': 'fa-envelope', 'CaseAsset': 'fa-gem',
        'CaseSummary': 'fa-file-contract', 'CasePanorama': 'fa-cube',
        'DocumentAutoGenerate': 'fa-magic', 'CaseDocument': 'fa-file-word',
    }
    for key, icon in icons.items():
        if key.lower() in tag.lower():
            return icon
    return 'fa-cube'


def extract_controller_info(content: str, filename: str, base_path: str = "") -> Optional[ApiController]:
    """Extract API endpoints from Java controller"""
    class_match = re.search(r'public\s+class\s+(\w+)', content)
    controller_name = class_match.group(1) if class_match else filename.replace('.java', '')
    
    path_match = re.search(r'@RequestMapping\s*\(\s*["\']([^"\']+)["\']', content)
    controller_path = path_match.group(1) if path_match else "/"
    
    class_comment = ""
    class_doc_match = re.search(r'/\*\*\s*\n(.*?)\*/', content, re.DOTALL)
    if class_doc_match:
        _, class_comment = parse_java_doc(class_doc_match.group(1))
    
    tags = controller_name.replace("Controller", "")
    
    controller = ApiController(
        name=controller_name,
        path=controller_path,
        description=class_comment,
        endpoints=[],
        tags=tags,
        icon=get_icon_for_tag(tags)
    )
    
    def get_permissions(block: str) -> List[str]:
        permissions = []
        auth_match = re.search(r'@PreAuthorize\s*\(\s*["\']([^"\']+)["\']', block)
        if auth_match:
            auth_str = auth_match.group(1)
            roles = re.findall(r"hasRole\s*\(\s*['\"]([^'\"]+)['\"]", auth_str)
            if roles:
                permissions = roles
            elif 'hasAnyRole' in auth_str:
                any_match = re.search(r'hasAnyRole\s*\(([^)]+)\)', auth_str)
                if any_match:
                    inner = any_match.group(1)
                    roles = re.findall(r"['\"]([^'\"]+)['\"]", inner)
                    permissions = roles
        return permissions
    
    lines = content.split('\n')
    i = 0
    
    while i < len(lines):
        line = lines[i]
        
        if '@GetMapping' in line or '@PostMapping' in line or '@PutMapping' in line or \
           '@DeleteMapping' in line or '@PatchMapping' in line:
            
            # Determine HTTP method
            if '@GetMapping' in line:
                http_method = 'GET'
                path_match = re.search(r'@GetMapping\s*\(\s*["\']([^"\']+)["\']', line)
            elif '@PostMapping' in line:
                http_method = 'POST'
                path_match = re.search(r'@PostMapping\s*\(\s*["\']([^"\']+)["\']', line)
            elif '@PutMapping' in line:
                http_method = 'PUT'
                path_match = re.search(r'@PutMapping\s*\(\s*["\']([^"\']+)["\']', line)
            elif '@DeleteMapping' in line:
                http_method = 'DELETE'
                path_match = re.search(r'@DeleteMapping\s*\(\s*["\']([^"\']+)["\']', line)
            elif '@PatchMapping' in line:
                http_method = 'PATCH'
                path_match = re.search(r'@PatchMapping\s*\(\s*["\']([^"\']+)["\']', line)
            else:
                i += 1
                continue
            
            method_path = path_match.group(1) if path_match else ""
            full_path = base_path + controller_path + method_path
            
            # Get JavaDoc comments
            comment_lines = []
            j = i - 1
            while j >= 0 and j > i - 15:
                prev = lines[j].strip()
                if prev.startswith('/**'):
                    comment_lines = [lines[j]]
                    k = j + 1
                    while k < len(lines) and not lines[k].strip().startswith('*/'):
                        comment_lines.append(lines[k])
                        k += 1
                    if k < len(lines):
                        comment_lines.append(lines[k])
                    break
                elif prev and not prev.startswith('*') and not prev.startswith('@'):
                    break
                j -= 1
            
            comment = '\n'.join(comment_lines)
            summary, description = parse_java_doc(comment)
            
            # Get permissions from surrounding context
            block_start = max(0, i - 25)
            block_end = min(len(lines), i + 15)
            block = '\n'.join(lines[block_start:block_end])
            permissions = get_permissions(block)
            
            # Extract method parameters
            params_text = ""
            method_found = False
            for k in range(i, min(i + 15, len(lines))):
                if 'public' in lines[k] and '(' in lines[k]:
                    params_start = lines[k].find('(')
                    params_text = lines[k][params_start+1:]
                    paren_depth = 1
                    for l in range(k + 1, len(lines)):
                        for ch in lines[l]:
                            if ch == '(':
                                paren_depth += 1
                            elif ch == ')':
                                paren_depth -= 1
                            if paren_depth <= 0:
                                params_text = params_text[:params_text.find(')')]
                                method_found = True
                                break
                        params_text += ' ' + lines[l]
                        if method_found:
                            break
                    if method_found:
                        break
            
            parameters, request_body_type = extract_parameters(params_text)
            
            # Generate examples based on endpoint type
            request_example = generate_request_example(http_method, parameters, request_body_type)
            response_example = generate_response_example(endpoint_type=tags)
            
            if not summary:
                summary = method_path or http_method
            
            endpoint = ApiEndpoint(
                method=http_method,
                path=method_path,
                full_path=full_path,
                summary=summary or http_method,
                description=description or summary,
                parameters=parameters,
                request_body=request_body_type,
                permissions=permissions,
                controller=controller_name,
                request_example=request_example,
                response_example=response_example
            )
            
            controller.endpoints.append(endpoint)
        
        i += 1
    
    return controller if controller.endpoints else None


def generate_request_example(method: str, parameters: List[ApiParameter], request_body: Optional[str]) -> str:
    """Generate example request body"""
    if method in ['GET', 'DELETE']:
        return ""
    
    example = {}
    for param in parameters:
        if param.name == "Request Body" or request_body:
            example = get_example_for_type(request_body or "Object")
            break
        elif param.param_type.lower() in ['string', 'integer', 'int', 'long', 'boolean', 'bool']:
            example[param.name] = get_example_value(param.param_type)
    
    return json.dumps(example, ensure_ascii=False, indent=2)


def generate_response_example(endpoint_type: str = "") -> str:
    """Generate example response"""
    response = {
        "success": True,
        "message": "操作成功",
        "data": {
            "id": 1,
            "name": "示例数据",
            "createdAt": datetime.now().isoformat()
        },
        "timestamp": int(datetime.now().timestamp() * 1000)
    }
    return json.dumps(response, ensure_ascii=False, indent=2)


def get_example_value(param_type: str) -> Any:
    """Get example value for parameter type"""
    type_map = {
        'string': '示例文本',
        'string': '示例文本',
        'integer': 1,
        'int': 1,
        'long': 1000000,
        'boolean': True,
        'bool': True,
        'double': 1.5,
        'float': 1.5,
        'date': '2024-01-01',
        'datetime': '2024-01-01 10:00:00',
    }
    for key, value in type_map.items():
        if key in param_type.lower():
            return value
    return None


def get_example_for_type(type_name: str) -> Dict:
    """Get example object for type name"""
    if 'case' in type_name.lower():
        return {
            "caseId": 1001,
            "caseName": "民事案件示例",
            "caseType": "CIVIL",
            "caseNumber": "2024MS001"
        }
    elif 'user' in type_name.lower():
        return {
            "userId": 1,
            "username": "admin",
            "realName": "管理员",
            "phone": "13800138000"
        }
    elif 'document' in type_name.lower() or 'template' in type_name.lower():
        return {
            "templateCode": "DOC001",
            "templateName": "起诉书模板",
            "category": "民事",
            "variables": {
                "partyName": "原告姓名",
                "defendantName": "被告姓名"
            }
        }
    else:
        return {
            "id": 1,
            "name": "示例对象",
            "description": "这是示例描述"
        }


# ==================== Cache ====================

_controllers_cache: List[ApiController] = []
_cache_loaded = False


def load_controllers() -> List[ApiController]:
    """Load and parse all controllers"""
    global _controllers_cache, _cache_loaded
    
    if _cache_loaded and _controllers_cache:
        return _controllers_cache
    
    controllers = []
    
    if not CONTROLLER_DIR.exists():
        print(f"Controller directory not found: {CONTROLLER_DIR}")
        return controllers
    
    for java_file in CONTROLLER_DIR.glob("*.java"):
        try:
            content = java_file.read_text(encoding='utf-8')
            controller = extract_controller_info(content, java_file.name)
            if controller:
                controllers.append(controller)
                print(f"Loaded: {controller.name} ({len(controller.endpoints)} endpoints)")
        except Exception as e:
            print(f"Failed: {java_file.name}: {e}")
    
    _controllers_cache = controllers
    _cache_loaded = True
    return controllers


def reload_controllers():
    """Force reload controllers from disk"""
    global _cache_loaded
    _cache_loaded = False
    return load_controllers()


# ==================== Flask Routes ====================

@app.route('/')
def index():
    """Main API documentation page"""
    return render_template('api_docs.html')


@app.route('/api/controllers')
def get_controllers():
    """Get all parsed controllers as JSON"""
    controllers = load_controllers()
    return jsonify({
        "success": True,
        "data": {
            "controllers": [asdict(c) for c in controllers],
            "stats": {
                "totalControllers": len(controllers),
                "totalEndpoints": sum(len(c.endpoints) for c in controllers),
                "protectedEndpoints": sum(1 for c in controllers for e in c.endpoints if e.permissions)
            },
            "generatedAt": datetime.now().isoformat()
        }
    })


@app.route('/api/controllers/<controller_name>')
def get_controller(controller_name: str):
    """Get specific controller details"""
    controllers = load_controllers()
    for controller in controllers:
        if controller.name.lower() == controller_name.lower():
            return jsonify({"success": True, "data": asdict(controller)})
    return jsonify({"success": False, "message": "Controller not found"}), 404


@app.route('/api/search')
def search_endpoints():
    """Search endpoints by keyword"""
    keyword = request.args.get('q', '').lower()
    controllers = load_controllers()
    
    results = []
    for controller in controllers:
        for endpoint in controller.endpoints:
            if (keyword in endpoint.summary.lower() or 
                keyword in endpoint.description.lower() or
                keyword in endpoint.path.lower() or
                keyword in controller.name.lower()):
                results.append({
                    "controller": controller.name,
                    "endpoint": asdict(endpoint)
                })
    
    return jsonify({"success": True, "data": results, "count": len(results)})


@app.route('/api/reload', methods=['POST'])
def reload_api():
    """Reload controllers from disk"""
    controllers = reload_controllers()
    return jsonify({
        "success": True,
        "message": f"Reloaded {len(controllers)} controllers",
        "data": {
            "totalControllers": len(controllers),
            "totalEndpoints": sum(len(c.endpoints) for c in controllers)
        }
    })


@app.route('/health')
def health():
    """Health check endpoint"""
    return jsonify({"status": "healthy", "timestamp": datetime.now().isoformat()})


# ==================== Template Creation ====================

def create_templates():
    """Create HTML template files"""
    templates_dir = PROJECT_ROOT / "templates"
    templates_dir.mkdir(exist_ok=True)
    
    template_content = '''<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>QingLang Legal Platform - API Documentation</title>
    <link href="https://cdn.jsdelivr.net/npm/font-awesome@6.4.0/css/all.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
    <style>
        :root {
            --primary: #2563eb;
            --primary-dark: #1d4ed8;
            --primary-light: #3b82f6;
            --secondary: #10b981;
            --danger: #ef4444;
            --warning: #f59e0b;
            --info: #6366f1;
            --dark: #1e293b;
            --gray: #64748b;
            --light-gray: #f1f5f9;
            --border: #e2e8f0;
            --bg: #ffffff;
            --sidebar-width: 280px;
            --header-height: 64px;
        }
        
        * { margin: 0; padding: 0; box-sizing: border-box; }
        
        body {
            font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
            color: var(--dark);
            background: var(--bg);
            line-height: 1.6;
        }
        
        /* Header */
        .header {
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            height: var(--header-height);
            background: linear-gradient(135deg, var(--primary), var(--primary-dark));
            color: #fff;
            display: flex;
            align-items: center;
            padding: 0 24px;
            box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
            z-index: 1000;
        }
        
        .header-logo {
            display: flex;
            align-items: center;
            gap: 12px;
        }
        
        .header-logo i { font-size: 28px; }
        .header-title { font-size: 20px; font-weight: 600; }
        .header-subtitle { font-size: 12px; opacity: 0.85; margin-left: 8px; }
        
        .header-actions {
            margin-left: auto;
            display: flex;
            gap: 12px;
            align-items: center;
        }
        
        .btn {
            padding: 8px 16px;
            border-radius: 8px;
            border: none;
            cursor: pointer;
            font-size: 14px;
            font-weight: 500;
            transition: all 0.2s;
            display: flex;
            align-items: center;
            gap: 6px;
        }
        
        .btn-primary {
            background: rgba(255,255,255,0.2);
            color: #fff;
        }
        
        .btn-primary:hover {
            background: rgba(255,255,255,0.3);
        }
        
        .header-version {
            background: rgba(255,255,255,0.2);
            padding: 6px 14px;
            border-radius: 20px;
            font-size: 13px;
        }
        
        /* Main Layout */
        .container {
            display: flex;
            margin-top: var(--header-height);
            min-height: calc(100vh - var(--header-height));
        }
        
        /* Sidebar */
        .sidebar {
            position: fixed;
            left: 0;
            top: var(--header-height);
            width: var(--sidebar-width);
            height: calc(100vh - var(--header-height));
            background: var(--bg);
            border-right: 1px solid var(--border);
            overflow-y: auto;
            padding: 16px 0;
        }
        
        .sidebar-section {
            margin-bottom: 8px;
        }
        
        .sidebar-title {
            padding: 8px 20px;
            font-size: 11px;
            font-weight: 600;
            color: var(--gray);
            text-transform: uppercase;
            letter-spacing: 0.5px;
        }
        
        .sidebar-item {
            display: flex;
            align-items: center;
            padding: 10px 20px;
            color: var(--gray);
            font-size: 14px;
            cursor: pointer;
            transition: all 0.2s;
            border-left: 3px solid transparent;
        }
        
        .sidebar-item:hover {
            background: var(--light-gray);
            color: var(--primary);
        }
        
        .sidebar-item.active {
            background: #eff6ff;
            color: var(--primary);
            border-left-color: var(--primary);
            font-weight: 500;
        }
        
        .sidebar-item i {
            width: 20px;
            margin-right: 10px;
            font-size: 14px;
        }
        
        .sidebar-item .count {
            margin-left: auto;
            background: var(--light-gray);
            padding: 2px 8px;
            border-radius: 10px;
            font-size: 11px;
        }
        
        /* Main Content */
        .main {
            flex: 1;
            margin-left: var(--sidebar-width);
            padding: 24px 32px;
            max-width: calc(100vw - var(--sidebar-width));
        }
        
        /* Stats Grid */
        .stats {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 16px;
            margin-bottom: 32px;
        }
        
        .stat-card {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
            padding: 24px;
            border-radius: 16px;
            box-shadow: 0 4px 16px rgba(102, 126, 234, 0.35);
        }
        
        .stat-card:nth-child(2) { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
        .stat-card:nth-child(3) { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
        .stat-card:nth-child(4) { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }
        
        .stat-card i {
            font-size: 28px;
            opacity: 0.9;
            margin-bottom: 12px;
        }
        
        .stat-card .value {
            font-size: 32px;
            font-weight: 700;
        }
        
        .stat-card .label {
            font-size: 14px;
            opacity: 0.9;
        }
        
        /* Search Box */
        .search-box {
            position: relative;
            margin-bottom: 24px;
        }
        
        .search-box input {
            width: 100%;
            padding: 14px 18px 14px 48px;
            border: 2px solid var(--border);
            border-radius: 12px;
            font-size: 15px;
            transition: all 0.2s;
        }
        
        .search-box input:focus {
            outline: none;
            border-color: var(--primary);
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
        }
        
        .search-box i {
            position: absolute;
            left: 18px;
            top: 50%;
            transform: translateY(-50%);
            color: var(--gray);
        }
        
        /* Module Cards */
        .module-card {
            background: var(--bg);
            border: 1px solid var(--border);
            border-radius: 16px;
            margin-bottom: 24px;
            overflow: hidden;
            box-shadow: 0 2px 8px rgba(0,0,0,0.04);
            transition: all 0.2s;
        }
        
        .module-card:hover {
            box-shadow: 0 4px 16px rgba(0,0,0,0.08);
        }
        
        .module-header {
            background: var(--light-gray);
            padding: 16px 20px;
            display: flex;
            align-items: center;
            cursor: pointer;
            transition: background 0.2s;
        }
        
        .module-header:hover {
            background: #e2e8f0;
        }
        
        .module-header i {
            font-size: 20px;
            margin-right: 12px;
            color: var(--primary);
        }
        
        .module-header h3 {
            font-size: 16px;
            font-weight: 600;
            flex: 1;
        }
        
        .module-header .method-count {
            background: var(--primary);
            color: #fff;
            padding: 4px 12px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: 500;
        }
        
        .module-header .toggle {
            margin-left: 12px;
            transition: transform 0.3s;
            color: var(--gray);
        }
        
        .module-header.collapsed .toggle {
            transform: rotate(-90deg);
        }
        
        .module-content {
            display: block;
        }
        
        .module-content.hidden {
            display: none;
        }
        
        /* Endpoint Item */
        .endpoint {
            border-bottom: 1px solid var(--border);
            padding: 20px;
            transition: background 0.2s;
        }
        
        .endpoint:last-child {
            border-bottom: none;
        }
        
        .endpoint:hover {
            background: #fafbfc;
        }
        
        .endpoint-header {
            display: flex;
            align-items: center;
            gap: 12px;
            margin-bottom: 10px;
        }
        
        .method-badge {
            padding: 5px 12px;
            border-radius: 6px;
            font-size: 12px;
            font-weight: 600;
            min-width: 70px;
            text-align: center;
            color: #fff;
        }
        
        .method-badge.GET { background: #10b981; }
        .method-badge.POST { background: #2563eb; }
        .method-badge.PUT { background: #f59e0b; }
        .method-badge.DELETE { background: #ef4444; }
        .method-badge.PATCH { background: #8b5cf6; }
        
        .endpoint-path {
            font-family: 'JetBrains Mono', monospace;
            font-size: 14px;
            color: var(--dark);
            background: var(--light-gray);
            padding: 5px 10px;
            border-radius: 6px;
        }
        
        .endpoint-summary {
            font-size: 15px;
            font-weight: 500;
            color: var(--dark);
            margin-bottom: 6px;
        }
        
        .endpoint-description {
            font-size: 13px;
            color: var(--gray);
            margin-bottom: 12px;
        }
        
        /* Permissions */
        .permissions {
            display: flex;
            flex-wrap: wrap;
            gap: 6px;
            margin-bottom: 12px;
        }
        
        .permission-badge {
            background: #fef2f2;
            color: #dc2626;
            padding: 3px 10px;
            border-radius: 6px;
            font-size: 11px;
            font-weight: 500;
        }
        
        /* Parameters Table */
        .params-table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 12px;
            font-size: 13px;
        }
        
        .params-table th {
            background: var(--light-gray);
            padding: 10px 12px;
            text-align: left;
            font-size: 11px;
            font-weight: 600;
            color: var(--gray);
            text-transform: uppercase;
        }
        
        .params-table td {
            padding: 10px 12px;
            border-bottom: 1px solid var(--border);
        }
        
        .params-table tr:last-child td {
            border-bottom: none;
        }
        
        .param-name {
            font-family: 'JetBrains Mono', monospace;
            color: var(--primary);
            font-weight: 500;
        }
        
        .param-type {
            font-family: 'JetBrains Mono', monospace;
            color: var(--info);
            font-size: 12px;
        }
        
        .required-badge {
            background: var(--danger);
            color: #fff;
            padding: 2px 6px;
            border-radius: 4px;
            font-size: 10px;
            margin-left: 6px;
        }
        
        .optional-badge {
            background: var(--light-gray);
            color: var(--gray);
            padding: 2px 6px;
            border-radius: 4px;
            font-size: 10px;
            margin-left: 6px;
        }
        
        /* Request/Response Examples */
        .example-section {
            margin-top: 16px;
        }
        
        .example-tabs {
            display: flex;
            gap: 8px;
            margin-bottom: 8px;
        }
        
        .example-tab {
            padding: 6px 12px;
            border-radius: 6px;
            font-size: 12px;
            font-weight: 500;
            cursor: pointer;
            background: var(--light-gray);
            color: var(--gray);
            border: none;
        }
        
        .example-tab.active {
            background: var(--primary);
            color: #fff;
        }
        
        .example-code {
            background: #1e293b;
            color: #e2e8f0;
            padding: 14px;
            border-radius: 8px;
            font-family: 'JetBrains Mono', monospace;
            font-size: 12px;
            overflow-x: auto;
            white-space: pre;
        }
        
        /* Test Section */
        .test-section {
            margin-top: 16px;
            padding-top: 16px;
            border-top: 1px dashed var(--border);
        }
        
        .test-btn {
            padding: 8px 16px;
            background: var(--secondary);
            color: #fff;
            border: none;
            border-radius: 8px;
            font-size: 13px;
            font-weight: 500;
            cursor: pointer;
            display: flex;
            align-items: center;
            gap: 6px;
            transition: all 0.2s;
        }
        
        .test-btn:hover {
            background: #059669;
            transform: translateY(-1px);
        }
        
        .test-result {
            margin-top: 12px;
            display: none;
        }
        
        .test-result.show {
            display: block;
        }
        
        .test-result pre {
            background: #f8fafc;
            border: 1px solid var(--border);
            padding: 12px;
            border-radius: 8px;
            font-size: 12px;
            max-height: 200px;
            overflow: auto;
        }
        
        /* Response Codes */
        .response-codes {
            margin-top: 12px;
            display: flex;
            gap: 8px;
        }
        
        .response-code {
            padding: 4px 10px;
            border-radius: 6px;
            font-size: 12px;
            font-weight: 500;
        }
        
        .response-code.success {
            background: #dcfce7;
            color: #166534;
        }
        
        .response-code.error {
            background: #fee2e2;
            color: #991b1b;
        }
        
        /* Footer */
        .footer {
            text-align: center;
            padding: 24px;
            color: var(--gray);
            font-size: 13px;
            border-top: 1px solid var(--border);
            margin-top: 48px;
        }
        
        /* Loading Spinner */
        .loading {
            display: flex;
            justify-content: center;
            align-items: center;
            height: 200px;
        }
        
        .spinner {
            width: 40px;
            height: 40px;
            border: 3px solid var(--border);
            border-top-color: var(--primary);
            border-radius: 50%;
            animation: spin 0.8s linear infinite;
        }
        
        @keyframes spin {
            to { transform: rotate(360deg); }
        }
        
        /* Scrollbar */
        ::-webkit-scrollbar {
            width: 8px;
            height: 8px;
        }
        
        ::-webkit-scrollbar-track {
            background: var(--light-gray);
        }
        
        ::-webkit-scrollbar-thumb {
            background: var(--border);
            border-radius: 4px;
        }
        
        ::-webkit-scrollbar-thumb:hover {
            background: var(--gray);
        }
        
        /* Responsive */
        @media (max-width: 768px) {
            .sidebar {
                transform: translateX(-100%);
                transition: transform 0.3s;
            }
            
            .sidebar.open {
                transform: translateX(0);
            }
            
            .main {
                margin-left: 0;
                padding: 16px;
            }
        }
        
        /* Animations */
        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(10px); }
            to { opacity: 1; transform: translateY(0); }
        }
        
        .module-card {
            animation: fadeIn 0.3s ease-out;
        }
        
        /* Toast Notification */
        .toast {
            position: fixed;
            bottom: 24px;
            right: 24px;
            background: var(--dark);
            color: #fff;
            padding: 14px 20px;
            border-radius: 10px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.15);
            z-index: 9999;
            display: none;
            animation: slideIn 0.3s ease-out;
        }
        
        .toast.show {
            display: block;
        }
        
        @keyframes slideIn {
            from { transform: translateX(100px); opacity: 0; }
            to { transform: translateX(0); opacity: 1; }
        }
    </style>
</head>
<body>
    <header class="header">
        <div class="header-logo">
            <i class="fas fa-balance-scale"></i>
            <span class="header-title">检管家平台</span>
            <span class="header-subtitle">API Documentation</span>
        </div>
        <div class="header-actions">
            <button class="btn btn-primary" onclick="reloadDocs()">
                <i class="fas fa-sync-alt"></i> 重新加载
            </button>
            <span class="header-version">v1.0.0</span>
        </div>
    </header>
    
    <div class="container">
        <aside class="sidebar" id="sidebar">
            <div class="sidebar-section">
                <div class="sidebar-title">快速导航</div>
                <div class="sidebar-item active" data-target="overview">
                    <i class="fas fa-home"></i>概览
                </div>
            </div>
            <div class="sidebar-section">
                <div class="sidebar-title">API 模块</div>
                <div id="sidebar-modules"></div>
            </div>
        </aside>
        
        <main class="main">
            <div id="loading" class="loading">
                <div class="spinner"></div>
            </div>
            
            <div id="content" style="display: none;">
                <div class="stats" id="stats-grid"></div>
                
                <div class="search-box">
                    <i class="fas fa-search"></i>
                    <input type="text" id="searchInput" placeholder="搜索API接口..." onkeyup="filterEndpoints()">
                </div>
                
                <div id="modules-container"></div>
                
                <div class="footer">
                    <p>检管家平台 API 文档 | 生成时间: <span id="generated-time"></span></p>
                    <p>支持交互式API测试 | 点击接口可展开详情</p>
                </div>
            </div>
        </main>
    </div>
    
    <div class="toast" id="toast"></div>
    
    <script>
        // State
        let apiData = null;
        let currentFilter = '';
        
        // Initialize
        document.addEventListener('DOMContentLoaded', () => {
            loadApiDocs();
        });
        
        async function loadApiDocs() {
            try {
                const response = await fetch('/api/controllers');
                const result = await response.json();
                
                if (result.success) {
                    apiData = result.data;
                    renderDocs(apiData);
                } else {
                    showToast('加载API文档失败');
                }
            } catch (error) {
                console.error('Failed to load API docs:', error);
                showToast('网络错误，请检查服务器');
            } finally {
                document.getElementById('loading').style.display = 'none';
                document.getElementById('content').style.display = 'block';
            }
        }
        
        function renderDocs(data) {
            const stats = data.stats;
            const controllers = data.controllers;
            
            // Render stats
            document.getElementById('stats-grid').innerHTML = `
                <div class="stat-card">
                    <i class="fas fa-cube"></i>
                    <div class="value">${stats.totalControllers}</div>
                    <div class="label">模块数量</div>
                </div>
                <div class="stat-card">
                    <i class="fas fa-plug"></i>
                    <div class="value">${stats.totalEndpoints}</div>
                    <div class="label">API接口</div>
                </div>
                <div class="stat-card">
                    <i class="fas fa-shield-alt"></i>
                    <div class="value">${stats.protectedEndpoints}</div>
                    <div class="label">需要认证</div>
                </div>
                <div class="stat-card">
                    <i class="fas fa-clock"></i>
                    <div class="value">${new Date(data.generatedAt).toLocaleString('zh-CN')}</div>
                    <div class="label">更新时间</div>
                </div>
            `;
            
            document.getElementById('generated-time').textContent = new Date(data.generatedAt).toLocaleString('zh-CN');
            
            // Group by tags
            const tagGroups = {};
            controllers.forEach(c => {
                const tag = c.tags || c.name.replace('Controller', '');
                if (!tagGroups[tag]) {
                    tagGroups[tag] = [];
                }
                tagGroups[tag].push(c);
            });
            
            // Render sidebar
            const sidebarModules = document.getElementById('sidebar-modules');
            sidebarModules.innerHTML = '';
            
            for (const [tag, tagControllers] of Object.entries(tagGroups)) {
                const count = tagControllers.reduce((sum, c) => sum + c.endpoints.length, 0);
                const icon = tagControllers[0].icon || 'fa-cube';
                sidebarModules.innerHTML += `
                    <div class="sidebar-item" data-target="module-${tag}">
                        <i class="fas ${icon}"></i>${tag}<span class="count">${count}</span>
                    </div>
                `;
            }
            
            // Add click handlers for sidebar
            document.querySelectorAll('.sidebar-item[data-target]').forEach(item => {
                item.addEventListener('click', () => {
                    const targetId = item.dataset.target;
                    const target = document.getElementById(targetId);
                    if (target) {
                        target.scrollIntoView({ behavior: 'smooth', block: 'start' });
                    }
                });
            });
            
            // Render modules
            const container = document.getElementById('modules-container');
            container.innerHTML = '';
            
            for (const [tag, tagControllers] of Object.entries(tagGroups)) {
                const icon = tagControllers[0].icon || 'fa-cube';
                const count = tagControllers.reduce((sum, c) => sum + c.endpoints.length, 0);
                
                let endpointsHtml = '';
                tagControllers.forEach(controller => {
                    controller.endpoints.forEach(endpoint => {
                        endpointsHtml += renderEndpoint(endpoint, controller.path);
                    });
                });
                
                container.innerHTML += `
                    <div class="module-card" id="module-${tag}">
                        <div class="module-header" onclick="toggleModule(this)">
                            <i class="fas ${icon}"></i>
                            <h3>${tag}</h3>
                            <span class="method-count">${count} 接口</span>
                            <i class="fas fa-chevron-down toggle"></i>
                        </div>
                        <div class="module-content">
                            ${endpointsHtml}
                        </div>
                    </div>
                `;
            }
        }
        
        function renderEndpoint(endpoint, basePath) {
            const fullPath = basePath + endpoint.path;
            const searchText = (endpoint.summary + ' ' + endpoint.description + ' ' + fullPath).toLowerCase().replace(/"/g, '&quot;');
            
            let paramsHtml = '';
            if (endpoint.parameters && endpoint.parameters.length > 0) {
                paramsHtml = `
                    <table class="params-table">
                        <thead>
                            <tr>
                                <th>参数名</th>
                                <th>类型</th>
                                <th>必填</th>
                                <th>说明</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${endpoint.parameters.map(p => `
                                <tr>
                                    <td><span class="param-name">${escapeHtml(p.name)}</span></td>
                                    <td><span class="param-type">${escapeHtml(p.param_type)}</span></td>
                                    <td>${p.required 
                                        ? '<span class="required-badge">必填</span>' 
                                        : '<span class="optional-badge">可选</span>'}</td>
                                    <td>${escapeHtml(p.description)}${p.default_value ? ` (默认: ${escapeHtml(p.default_value)})` : ''}</td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                `;
            }
            
            let permissionsHtml = '';
            if (endpoint.permissions && endpoint.permissions.length > 0) {
                permissionsHtml = `
                    <div class="permissions">
                        ${endpoint.permissions.map(p => `<span class="permission-badge">${escapeHtml(p)}</span>`).join('')}
                    </div>
                `;
            }
            
            let requestExampleHtml = '';
            if (endpoint.request_example) {
                requestExampleHtml = `
                    <div class="example-section">
                        <div class="example-tabs">
                            <button class="example-tab active" onclick="toggleExample(this, 'request')">请求示例</button>
                            <button class="example-tab" onclick="toggleExample(this, 'response')">响应示例</button>
                        </div>
                        <pre class="example-code" data-type="request">${escapeHtml(endpoint.request_example)}</pre>
                        <pre class="example-code" data-type="response" style="display:none;">${escapeHtml(endpoint.response_example)}</pre>
                    </div>
                `;
            }
            
            let testSectionHtml = '';
            if (endpoint.method !== 'DELETE') {
                testSectionHtml = `
                    <div class="test-section">
                        <button class="test-btn" onclick="testEndpoint('${endpoint.method}', '${fullPath}', this)">
                            <i class="fas fa-play"></i> 发送测试请求
                        </button>
                        <div class="test-result">
                            <pre></pre>
                        </div>
                    </div>
                `;
            }
            
            return `
                <div class="endpoint" data-search="${searchText}">
                    <div class="endpoint-header">
                        <span class="method-badge ${endpoint.method}">${endpoint.method}</span>
                        <span class="endpoint-path">${escapeHtml(fullPath)}</span>
                    </div>
                    <div class="endpoint-summary">${escapeHtml(endpoint.summary)}</div>
                    ${endpoint.description ? `<div class="endpoint-description">${escapeHtml(endpoint.description)}</div>` : ''}
                    ${permissionsHtml}
                    ${paramsHtml}
                    ${requestExampleHtml}
                    ${testSectionHtml}
                    <div class="response-codes">
                        <span class="response-code success">200 OK</span>
                        <span class="response-code error">400 Bad Request</span>
                        <span class="response-code error">401 Unauthorized</span>
                        <span class="response-code error">403 Forbidden</span>
                    </div>
                </div>
            `;
        }
        
        function toggleModule(header) {
            header.classList.toggle('collapsed');
            header.nextElementSibling.classList.toggle('hidden');
        }
        
        function toggleExample(btn, type) {
            const section = btn.closest('.example-section');
            section.querySelectorAll('.example-tab').forEach(t => t.classList.remove('active'));
            btn.classList.add('active');
            
            section.querySelectorAll('.example-code').forEach(code => {
                code.style.display = code.dataset.type === type ? 'block' : 'none';
            });
        }
        
        function filterEndpoints() {
            const q = document.getElementById('searchInput').value.toLowerCase();
            currentFilter = q;
            
            document.querySelectorAll('.endpoint').forEach(e => {
                const searchText = e.dataset.search;
                const match = searchText.indexOf(q) >= 0 || q === '';
                e.style.display = match ? 'block' : 'none';
            });
            
            document.querySelectorAll('.module-card').forEach(m => {
                let visible = 0;
                m.querySelectorAll('.endpoint').forEach(e => {
                    if (e.style.display !== 'none') visible++;
                });
                m.style.display = (visible === 0 && q !== '') ? 'none' : 'block';
            });
        }
        
        async function testEndpoint(method, path, btn) {
            const resultDiv = btn.nextElementSibling;
            const pre = resultDiv.querySelector('pre');
            
            btn.disabled = true;
            btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> 测试中...';
            resultDiv.classList.add('show');
            pre.textContent = '正在发送请求...';
            
            try {
                const response = await fetch(path, {
                    method: method,
                    headers: {
                        'Content-Type': 'application/json',
                        'Authorization': 'Bearer <your-token-here>'
                    }
                });
                
                const data = await response.text();
                pre.textContent = `状态码: ${response.status} ${response.statusText}\n\n响应:\n${formatJson(data)}`;
                pre.style.color = response.ok ? '#166534' : '#991b1b';
            } catch (error) {
                pre.textContent = `错误: ${error.message}\n\n提示: 请确保后端服务正在运行\n或者配置正确的API地址`;
                pre.style.color = '#991b1b';
            } finally {
                btn.disabled = false;
                btn.innerHTML = '<i class="fas fa-play"></i> 发送测试请求';
            }
        }
        
        function formatJson(str) {
            try {
                return JSON.stringify(JSON.parse(str), null, 2);
            } catch {
                return str;
            }
        }
        
        function escapeHtml(text) {
            if (!text) return '';
            const div = document.createElement('div');
            div.textContent = text;
            return div.innerHTML;
        }
        
        function showToast(message) {
            const toast = document.getElementById('toast');
            toast.textContent = message;
            toast.classList.add('show');
            setTimeout(() => toast.classList.remove('show'), 3000);
        }
        
        async function reloadDocs() {
            document.getElementById('loading').style.display = 'flex';
            document.getElementById('content').style.display = 'none';
            
            try {
                await fetch('/api/reload', { method: 'POST' });
                await loadApiDocs();
                showToast('文档已重新加载');
            } catch (error) {
                showToast('重新加载失败');
            }
        }
    </script>
</body>
</html>
'''
    
    template_path = templates_dir / "api_docs.html"
    template_path.write_text(template_content, encoding='utf-8')
    print(f"Template created: {template_path}")


# ==================== Main ====================

if __name__ == "__main__":
    print("=" * 60)
    print("JianGuanJia Legal Platform - Flask API Documentation Server")
    print("=" * 60)
    
    # Create templates
    create_templates()
    
    print("\nStarting Flask server...")
    print("Documentation URL: http://localhost:5000")
    print("API JSON URL: http://localhost:5000/api/controllers")
    print("Health Check: http://localhost:5000/health")
    print("=" * 60)
    
    # Run Flask
    app.run(host='0.0.0.0', port=5000, debug=True)
