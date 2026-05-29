#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
JianGuanJia Legal Platform - API Documentation Generator
Generates static HTML API docs from Java Controller source code
"""

import os
import re
import json
from pathlib import Path
from typing import List, Optional
from dataclasses import dataclass, field, asdict
from datetime import datetime
import html

# Project paths
PROJECT_ROOT = Path(r"D:\ProjectSpace\LawyerAssistant")
CONTROLLER_DIR = PROJECT_ROOT / "government_edition" / "backend" / "src" / "main" / "java" / "com" / "legal" / "government" / "controller"
OUTPUT_DIR = PROJECT_ROOT / "government_edition" / "api_docs"
OUTPUT_HTML = OUTPUT_DIR / "index.html"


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
    summary: str
    description: str
    parameters: List[ApiParameter] = field(default_factory=list)
    request_body: Optional[str] = None
    response_type: str = "JSON"
    permissions: List[str] = field(default_factory=list)
    controller: str = ""
    controller_path: str = ""


@dataclass
class ApiController:
    name: str
    path: str
    description: str
    endpoints: List[ApiEndpoint] = field(default_factory=list)
    tags: str = ""


def parse_java_doc(comment: str) -> tuple:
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


def extract_controller_info(content: str, filename: str) -> Optional[ApiController]:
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
        tags=tags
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
            
            if '@GetMapping' in line:
                http_method = 'GET'
            elif '@PostMapping' in line:
                http_method = 'POST'
            elif '@PutMapping' in line:
                http_method = 'PUT'
            elif '@DeleteMapping' in line:
                http_method = 'DELETE'
            elif '@PatchMapping' in line:
                http_method = 'PATCH'
            else:
                i += 1
                continue
            
            comment_lines = []
            j = i - 1
            while j >= 0 and j > i - 10:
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
            
            block_start = max(0, i - 20)
            block_end = min(len(lines), i + 10)
            block = '\n'.join(lines[block_start:block_end])
            permissions = get_permissions(block)
            
            params_text = ""
            method_found = False
            for k in range(i, min(i + 10, len(lines))):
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
            
            if not summary:
                summary = controller_path
            
            endpoint = ApiEndpoint(
                method=http_method,
                path=controller_path,
                summary=summary or http_method,
                description=description or summary,
                parameters=parameters,
                request_body=request_body_type,
                permissions=permissions,
                controller=controller_name,
                controller_path=controller_path
            )
            
            controller.endpoints.append(endpoint)
        
        i += 1
    
    return controller if controller.endpoints else None


def parse_all_controllers() -> List[ApiController]:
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
                print(f"Parsed: {controller.name} ({len(controller.endpoints)} endpoints)")
        except Exception as e:
            print(f"Failed: {java_file.name}: {e}")
    
    return controllers


def get_icon_for_tag(tag: str) -> str:
    icons = {
        'Auth': 'fas fa-lock', 'User': 'fas fa-user', 'Case': 'fas fa-briefcase',
        'TimeLimit': 'fas fa-clock', 'Assessment': 'fas fa-chart-bar', 'Summary': 'fas fa-file-alt',
        'Indicator': 'fas fa-tasks', 'Document': 'fas fa-file', 'Dashboard': 'fas fa-desktop',
        'AIAssistant': 'fas fa-robot', 'CardFill': 'fas fa-clipboard-list', 'Todo': 'fas fa-check-circle',
        'Evaluation': 'fas fa-clipboard-check', 'FrequentIssue': 'fas fa-exclamation-triangle',
        'DataCockpit': 'fas fa-chart-pie', 'Message': 'fas fa-envelope', 'CaseAsset': 'fas fa-gem',
        'CaseSummary': 'fas fa-file-contract', 'CasePanorama': 'fas fa-cube',
    }
    for key, icon in icons.items():
        if key.lower() in tag.lower():
            return icon
    return 'fas fa-cube'


def generate_html(controllers: List[ApiController]) -> str:
    total_apis = sum(len(c.endpoints) for c in controllers)
    
    tag_groups = {}
    for controller in controllers:
        tag = controller.tags if controller.tags else controller.name
        if tag not in tag_groups:
            tag_groups[tag] = []
        tag_groups[tag].append(controller)
    
    now_str = datetime.now().strftime('%Y-%m-%d %H:%M:%S')
    
    # Build HTML in parts to avoid f-string issues
    html_parts = []
    
    # Head section
    head = '''<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>QingLang Legal Platform - API Documentation</title>
    <link href="https://cdn.jsdelivr.net/npm/font-awesome@6.4.0/css/all.min.css" rel="stylesheet">
    <style>
        :root {
            --primary: #1a73e8;
            --primary-dark: #1557b0;
            --secondary: #34a853;
            --danger: #ea4335;
            --warning: #fbbc04;
            --info: #4285f4;
            --dark: #202124;
            --gray: #5f6368;
            --light-gray: #f1f3f4;
            --border: #dadce0;
            --bg: #ffffff;
            --sidebar: 280px;
        }
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; color: var(--dark); background: var(--bg); line-height: 1.6; }
        .header { position: fixed; top: 0; left: 0; right: 0; height: 64px; background: linear-gradient(135deg, var(--primary), var(--primary-dark)); color: #fff; display: flex; align-items: center; padding: 0 24px; box-shadow: 0 2px 8px rgba(26,115,232,.3); z-index: 1000; }
        .header-logo { display: flex; align-items: center; gap: 12px; }
        .header-logo i { font-size: 28px; }
        .header-title { font-size: 20px; font-weight: 600; }
        .header-version { margin-left: auto; background: rgba(255,255,255,.2); padding: 4px 12px; border-radius: 12px; font-size: 12px; }
        .container { display: flex; margin-top: 64px; min-height: calc(100vh - 64px); }
        .sidebar { position: fixed; left: 0; top: 64px; width: var(--sidebar); height: calc(100vh - 64px); background: var(--bg); border-right: 1px solid var(--border); overflow-y: auto; padding: 16px 0; }
        .sidebar-section { margin-bottom: 8px; }
        .sidebar-title { padding: 8px 20px; font-size: 11px; font-weight: 600; color: var(--gray); text-transform: uppercase; letter-spacing: .5px; }
        .sidebar-item { display: flex; align-items: center; padding: 10px 20px; color: var(--gray); font-size: 14px; cursor: pointer; transition: all .2s; border-left: 3px solid transparent; }
        .sidebar-item:hover { background: var(--light-gray); color: var(--primary); }
        .sidebar-item.active { background: #e8f0fe; color: var(--primary); border-left-color: var(--primary); font-weight: 500; }
        .sidebar-item i { width: 20px; margin-right: 10px; font-size: 14px; }
        .sidebar-item .count { margin-left: auto; background: var(--light-gray); padding: 2px 8px; border-radius: 10px; font-size: 11px; color: var(--gray); }
        .main { flex: 1; margin-left: var(--sidebar); padding: 24px 32px; max-width: 1200px; }
        .stats { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 16px; margin-bottom: 32px; }
        .stat-card { background: linear-gradient(135deg, #667eea, #764ba2); color: #fff; padding: 24px; border-radius: 12px; box-shadow: 0 4px 12px rgba(102,126,234,.3); }
        .stat-card:nth-child(2) { background: linear-gradient(135deg, #f093fb, #f5576c); }
        .stat-card:nth-child(3) { background: linear-gradient(135deg, #4facfe, #00f2fe); }
        .stat-card:nth-child(4) { background: linear-gradient(135deg, #43e97b, #38f9d7); }
        .stat-card i { font-size: 32px; opacity: .8; margin-bottom: 12px; }
        .stat-card .value { font-size: 32px; font-weight: 700; }
        .stat-card .label { font-size: 14px; opacity: .9; }
        .module-card { background: var(--bg); border: 1px solid var(--border); border-radius: 12px; margin-bottom: 24px; overflow: hidden; box-shadow: 0 2px 8px rgba(0,0,0,.04); }
        .module-header { background: var(--light-gray); padding: 16px 20px; display: flex; align-items: center; cursor: pointer; transition: background .2s; }
        .module-header:hover { background: #e8eaed; }
        .module-header i { font-size: 20px; margin-right: 12px; color: var(--primary); }
        .module-header h3 { font-size: 16px; font-weight: 600; flex: 1; }
        .module-header .method-count { background: var(--primary); color: #fff; padding: 4px 10px; border-radius: 12px; font-size: 12px; font-weight: 500; }
        .module-header .toggle { margin-left: 12px; transition: transform .3s; }
        .module-header.collapsed .toggle { transform: rotate(-90deg); }
        .module-content { display: block; }
        .module-content.hidden { display: none; }
        .endpoint { border-bottom: 1px solid var(--border); padding: 20px; }
        .endpoint:last-child { border-bottom: none; }
        .endpoint-header { display: flex; align-items: flex-start; gap: 12px; margin-bottom: 12px; }
        .method-badge { padding: 4px 10px; border-radius: 4px; font-size: 12px; font-weight: 600; min-width: 60px; text-align: center; color: #fff; }
        .method-badge.GET { background: #34a853; }
        .method-badge.POST { background: #1a73e8; }
        .method-badge.PUT { background: #fbbc04; color: #333; }
        .method-badge.DELETE { background: #ea4335; }
        .method-badge.PATCH { background: #9334e6; }
        .endpoint-path { font-family: "SF Mono", Monaco, Consolas, monospace; font-size: 14px; color: var(--dark); background: var(--light-gray); padding: 4px 8px; border-radius: 4px; }
        .endpoint-summary { font-size: 15px; font-weight: 500; color: var(--dark); margin-bottom: 8px; }
        .endpoint-description { font-size: 13px; color: var(--gray); margin-bottom: 16px; }
        .permissions { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 16px; }
        .permission-badge { background: #fce8e6; color: #c5221f; padding: 2px 8px; border-radius: 4px; font-size: 11px; font-weight: 500; }
        .params-table { width: 100%; border-collapse: collapse; margin-top: 12px; }
        .params-table th { background: var(--light-gray); padding: 10px 12px; text-align: left; font-size: 12px; font-weight: 600; color: var(--gray); text-transform: uppercase; }
        .params-table td { padding: 10px 12px; border-bottom: 1px solid var(--border); font-size: 13px; }
        .params-table tr:last-child td { border-bottom: none; }
        .param-name { font-family: monospace; color: var(--primary); font-weight: 500; }
        .param-type { font-family: monospace; color: var(--info); font-size: 12px; }
        .required-badge { background: var(--danger); color: #fff; padding: 1px 4px; border-radius: 3px; font-size: 10px; margin-left: 6px; }
        .optional-badge { background: var(--light-gray); color: var(--gray); padding: 1px 4px; border-radius: 3px; font-size: 10px; margin-left: 6px; }
        .request-body { margin-top: 12px; background: #f8f9fa; padding: 12px; border-radius: 6px; border-left: 3px solid var(--info); }
        .request-body-title { font-size: 12px; font-weight: 600; color: var(--gray); margin-bottom: 8px; }
        .request-body-type { font-family: monospace; color: var(--info); font-size: 13px; }
        .search-box { position: relative; margin-bottom: 24px; }
        .search-box input { width: 100%; padding: 12px 16px 12px 44px; border: 2px solid var(--border); border-radius: 8px; font-size: 14px; }
        .search-box input:focus { outline: none; border-color: var(--primary); }
        .search-box i { position: absolute; left: 16px; top: 50%; transform: translateY(-50%); color: var(--gray); }
        .response-codes { margin-top: 12px; display: flex; gap: 8px; }
        .response-code { padding: 4px 10px; border-radius: 4px; font-size: 12px; font-weight: 500; }
        .response-code.success { background: #e6f4ea; color: #137333; }
        .response-code.error { background: #fce8e6; color: #c5221f; }
        .footer { text-align: center; padding: 24px; color: var(--gray); font-size: 13px; border-top: 1px solid var(--border); margin-top: 48px; }
        code { background: var(--light-gray); padding: 2px 6px; border-radius: 3px; font-family: monospace; font-size: 13px; }
        @keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
        .module-card { animation: fadeIn .3s ease-out; }
        html { scroll-behavior: smooth; }
        ::-webkit-scrollbar { width: 8px; } ::-webkit-scrollbar-track { background: var(--light-gray); } ::-webkit-scrollbar-thumb { background: var(--border); border-radius: 4px; }
        @media(max-width:768px) { .sidebar { transform: translateX(-100%); } .main { margin-left: 0; } }
    </style>
</head>
<body>
    <header class="header">
        <div class="header-logo">
            <i class="fas fa-balance-scale"></i>
            <span class="header-title">QingLang Legal Platform - API Documentation</span>
        </div>
        <span class="header-version">v1.0.0</span>
    </header>
    
    <div class="container">
        <aside class="sidebar">
            <div class="sidebar-section">
                <div class="sidebar-title">Quick Navigation</div>
                <a class="sidebar-item" href="#overview"><i class="fas fa-home"></i>Overview</a>
            </div>
            <div class="sidebar-section">
                <div class="sidebar-title">API Modules</div>
'''
    html_parts.append(head)
    
    # Sidebar modules
    for tag, tag_controllers in tag_groups.items():
        count = sum(len(c.endpoints) for c in tag_controllers)
        icon = get_icon_for_tag(tag)
        item = f'''
                <div class="sidebar-item" data-target="module-{tag}">
                    <i class="{icon}"></i>{tag}<span class="count">{count}</span>
                </div>
'''
        html_parts.append(item)
    
    # Main content header
    main_header = '''
            </div>
        </aside>
        
        <main class="main">
            <div class="stats" id="overview">
                <div class="stat-card">
                    <i class="fas fa-cube"></i>
                    <div class="value">''' + str(len(controllers)) + '''</div>
                    <div class="label">Modules</div>
                </div>
                <div class="stat-card">
                    <i class="fas fa-plug"></i>
                    <div class="value">''' + str(total_apis) + '''</div>
                    <div class="label">API Endpoints</div>
                </div>
                <div class="stat-card">
                    <i class="fas fa-shield-alt"></i>
                    <div class="value">''' + str(sum(len(c.endpoints) for c in controllers if any(e.permissions for e in c.endpoints))) + '''</div>
                    <div class="label">Protected APIs</div>
                </div>
                <div class="stat-card">
                    <i class="fas fa-clock"></i>
                    <div class="value">''' + now_str + '''</div>
                    <div class="label">Last Updated</div>
                </div>
            </div>
            
            <div class="search-box">
                <i class="fas fa-search"></i>
                <input type="text" id="searchInput" placeholder="Search endpoints..." onkeyup="filterEndpoints()">
            </div>
'''
    html_parts.append(main_header)
    
    # Module cards
    for tag, tag_controllers in tag_groups.items():
        module_count = sum(len(c.endpoints) for c in tag_controllers)
        icon = get_icon_for_tag(tag)
        
        card = f'''
            <div class="module-card" id="module-{tag}">
                <div class="module-header">
                    <i class="{icon}"></i>
                    <h3>{tag}</h3>
                    <span class="method-count">{module_count} endpoints</span>
                    <i class="fas fa-chevron-down toggle"></i>
                </div>
                <div class="module-content">
'''
        html_parts.append(card)
        
        for controller in tag_controllers:
            for endpoint in controller.endpoints:
                endpoint_path = endpoint.controller_path
                search_text = html.escape((endpoint.summary + ' ' + endpoint.description + ' ' + endpoint_path).lower())
                
                ep = f'''
                    <div class="endpoint" data-search="{search_text}">
                        <div class="endpoint-header">
                            <span class="method-badge {endpoint.method}">{endpoint.method}</span>
                            <span class="endpoint-path">{html.escape(endpoint_path)}</span>
                        </div>
                        <div class="endpoint-summary">{html.escape(endpoint.summary)}</div>
'''
                html_parts.append(ep)
                
                if endpoint.description and endpoint.description != endpoint.summary:
                    html_parts.append(f'<div class="endpoint-description">{html.escape(endpoint.description)}</div>')
                
                if endpoint.permissions:
                    html_parts.append('<div class="permissions">')
                    for perm in endpoint.permissions:
                        html_parts.append(f'<span class="permission-badge">{html.escape(perm)}</span>')
                    html_parts.append('</div>')
                
                if endpoint.parameters:
                    table = '''
                        <table class="params-table">
                            <thead><tr><th>Parameter</th><th>Type</th><th>Required</th><th>Description</th></tr></thead>
                            <tbody>
'''
                    html_parts.append(table)
                    for param in endpoint.parameters:
                        req = '<span class="required-badge">Required</span>' if param.required else '<span class="optional-badge">Optional</span>'
                        dflt = f' (Default: {param.default_value})' if param.default_value else ''
                        row = f'''<tr><td><span class="param-name">{html.escape(param.name)}</span></td>
                                   <td><span class="param-type">{html.escape(param.param_type)}</span></td>
                                   <td>{req}</td><td>{html.escape(param.description)}{dflt}</td></tr>
'''
                        html_parts.append(row)
                    html_parts.append('</tbody></table>')
                
                if endpoint.request_body:
                    rb = f'''<div class="request-body"><div class="request-body-title">Request Body</div>
                              <div class="request-body-type">{html.escape(endpoint.request_body)}</div></div>'''
                    html_parts.append(rb)
                
                html_parts.append('''
                        <div class="response-codes">
                            <span class="response-code success">200 OK</span>
                            <span class="response-code error">400 Bad Request</span>
                            <span class="response-code error">401 Unauthorized</span>
                            <span class="response-code error">403 Forbidden</span>
                        </div>
                    </div>
''')
        
        html_parts.append('</div></div>')
    
    # Footer and scripts
    footer = f'''
            <div class="footer">
                <p>QingLang Legal Platform API Documentation | Generated: {now_str}</p>
                <p>Contact support for questions</p>
            </div>
        </main>
    </div>
    
    <script>
        document.querySelectorAll('.module-header').forEach(function(h) {{
            h.addEventListener('click', function() {{
                this.classList.toggle('collapsed');
                this.nextElementSibling.classList.toggle('hidden');
            }});
        }});
        function filterEndpoints() {{
            var q = document.getElementById('searchInput').value.toLowerCase();
            document.querySelectorAll('.endpoint').forEach(function(e) {{
                var searchText = e.getAttribute('data-search');
                var match = searchText.indexOf(q) >= 0 || q === '';
                e.style.display = match ? 'block' : 'none';
            }});
            document.querySelectorAll('.module-card').forEach(function(m) {{
                var visible = 0;
                m.querySelectorAll('.endpoint').forEach(function(e) {{
                    if (e.style.display !== 'none') visible++;
                }});
                m.style.display = (visible === 0 && q !== '') ? 'none' : 'block';
            }});
        }}
        document.querySelectorAll('.sidebar-item[data-target]').forEach(function(item) {{
            item.addEventListener('click', function() {{
                var targetId = this.getAttribute('data-target');
                var target = document.getElementById(targetId);
                if (target) target.scrollIntoView({{behavior: 'smooth'}});
            }});
        }});
    </script>
</body>
</html>
'''
    html_parts.append(footer)
    
    return ''.join(html_parts)


def main():
    print("=" * 60)
    print("JianGuanJia Legal Platform - API Documentation Generator")
    print("=" * 60)
    
    print(f"\nController directory: {CONTROLLER_DIR}")
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    
    print("\n[1/3] Parsing Controller files...")
    controllers = parse_all_controllers()
    print(f"\nParsed {len(controllers)} Controllers")
    
    print("\n[2/3] Generating HTML documentation...")
    html_content = generate_html(controllers)
    OUTPUT_HTML.write_text(html_content, encoding='utf-8')
    print(f"HTML generated: {OUTPUT_HTML}")
    
    print("\n[3/3] Generating JSON data...")
    json_data = {
        "name": "QingLang Legal Platform API",
        "version": "1.0.0",
        "description": "Legal Platform API Documentation",
        "generatedAt": datetime.now().isoformat(),
        "controllers": [
            {
                "name": c.name, "path": c.path, "description": c.description, "tags": c.tags,
                "endpoints": [
                    {"method": e.method, "path": e.path, "summary": e.summary, "description": e.description,
                     "parameters": [asdict(p) for p in e.parameters], "requestBody": e.request_body,
                     "responseType": e.response_type, "permissions": e.permissions}
                    for e in c.endpoints
                ]
            }
            for c in controllers
        ]
    }
    
    json_file = OUTPUT_DIR / "api.json"
    json_file.write_text(json.dumps(json_data, ensure_ascii=False, indent=2), encoding='utf-8')
    print(f"JSON generated: {json_file}")
    
    print("\n" + "=" * 60)
    print("Documentation generated successfully!")
    print(f"HTML: {OUTPUT_HTML}")
    print(f"JSON: {json_file}")
    print("=" * 60)


if __name__ == "__main__":
    main()
