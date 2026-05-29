#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
检管家平台 - Flask API文档服务器
提供在线API文档浏览和调试功能
"""

import os
import re
import json
from pathlib import Path
from typing import List, Optional, Dict, Any
from dataclasses import dataclass, field, asdict
from datetime import datetime
import mimetypes

try:
    from flask import Flask, send_file, jsonify, request, Response
    from flask_cors import CORS
except ImportError:
    print("正在安装 Flask 依赖...")
    os.system("pip install flask flask-cors")
    from flask import Flask, send_file, jsonify, request, Response
    from flask_cors import CORS

# ==================== 数据模型 ====================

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


# ==================== 解析器 ====================

PROJECT_ROOT = Path(__file__).parent.parent
CONTROLLER_DIR = PROJECT_ROOT / "government_edition" / "backend" / "src" / "main" / "java" / "com" / "legal" / "government" / "controller"


def extract_controller_info(java_content: str, filename: str) -> Optional[ApiController]:
    """从Java文件提取Controller信息"""
    
    class_comment = ""
    class_match = re.search(r'/\*\*\s*\n(.*?)\*/', java_content, re.DOTALL)
    if class_match:
        class_comment = class_match.group(1).strip()
        class_comment = re.sub(r'\s*\*\s*', '', class_comment).strip()

    controller_match = re.search(r'@RestController\s*\n\s*@RequestMapping\s*\(\s*["\']([^"\']+)["\']', java_content)
    if not controller_match:
        return None

    controller_path = controller_match.group(1)
    class_name = re.search(r'public\s+class\s+(\w+)', java_content)
    controller_name = class_name.group(1) if class_name else filename.replace('.java', '')

    tags = []
    if "Controller" in controller_name:
        tags = [controller_name.replace("Controller", "")]

    controller = ApiController(
        name=controller_name,
        path=controller_path,
        description=class_comment,
        endpoints=[],
        tags=",".join(tags)
    )

    method_pattern = re.compile(
        r'/\*\*\s*\n(.*?)\*/\s*\n\s*'
        r'(@\w+)\s*(?:\([^)]*\)\s*)?'
        r'(?:@\w+\s*(?:\([^)]*\)\s*)?)*'
        r'public\s+([\w<>, ]+)\s+'
        r'(\w+)\s*\('
        r'([^)]*)\)',
        re.DOTALL
    )

    for match in method_pattern.finditer(java_content):
        comment_block = match.group(1)
        http_method = match.group(2).upper()
        return_type = match.group(3).strip()
        method_name = match.group(4)
        params_str = match.group(5)

        if method_name.startswith('getClass') or method_name.startswith('$'):
            continue

        if http_method not in ['GET', 'POST', 'PUT', 'DELETE', 'PATCH']:
            continue

        method_description = ""
        if comment_block:
            lines = comment_block.split('\n')
            for line in lines:
                line = line.strip().lstrip('*').strip()
                if line:
                    method_description += line + " "

        method_summary = method_description.split('。')[0].strip() if method_description else method_name.replace('_', ' ')

        method_path = ""
        method_annotations = re.findall(r'@\w+\s*\(\s*["\']([^"\']*)["\']\s*\)', match.group(0))
        for ann in method_annotations:
            if ann and not ann.startswith('has') and not ann.startswith('role'):
                method_path = ann
                break

        full_path = controller_path
        if method_path:
            full_path = method_path if method_path.startswith('/') else controller_path.rstrip('/') + '/' + method_path

        parameters = []
        if params_str.strip():
            param_parts = re.split(r',\s*(?=@)', params_str)
            for param_str in param_parts:
                param_str = param_str.strip()
                if not param_str:
                    continue

                annotations_match = re.findall(r'@(\w+)(?:\([^)]*\))?', param_str)
                annotations = ' '.join(annotations_match)

                param_match = re.match(r'(.+?)\s+(\w+)\s*$', param_str)
                if param_match:
                    param_type = param_match.group(1).strip()
                    param_name = param_match.group(2).strip()

                    if param_name.startswith('@'):
                        continue

                    required = 'required' in param_str.lower() and 'required = false' not in param_str.lower()
                    default_value = None
                    default_match = re.search(r'defaultValue\s*=\s*["\']?([^"\')\s,]+)', param_str)
                    if default_match:
                        default_value = default_match.group(1)

                    desc = f"{param_name}"
                    if 'header' in annotations.lower():
                        desc = f"请求头参数 - {param_name}"
                    elif 'path' in annotations.lower():
                        desc = f"路径参数 - {param_name}"
                    elif 'body' in annotations.lower():
                        desc = f"请求体参数"

                    parameters.append(ApiParameter(
                        name=param_name,
                        param_type=param_type,
                        required=required,
                        description=desc,
                        default_value=default_value
                    ))

        has_request_body = '@RequestBody' in params_str
        request_body_type = None
        if has_request_body:
            body_match = re.search(r'@RequestBody\s+([\w<>]+)', params_str)
            if body_match:
                request_body_type = body_match.group(1)

        path_vars = re.findall(r'\{([^}]+)\}', full_path)
        for pv in path_vars:
            if not any(p.name == pv for p in parameters):
                parameters.insert(0, ApiParameter(
                    name=pv,
                    param_type="Path Variable",
                    required=True,
                    description=f"路径参数 - {pv}"
                ))

        permissions = []
        pre_auth_matches = re.findall(r'@PreAuthorize\s*\(\s*["\']([^"\']+)["\']', java_content)
        for pre_auth in pre_auth_matches:
            roles = re.findall(r"hasRole\(['\"]([^'\"]+)['\"]\)", pre_auth)
            permissions.extend([r.strip() for r in roles])

        endpoint = ApiEndpoint(
            method=http_method,
            path=full_path,
            summary=method_summary,
            description=method_description.strip(),
            parameters=parameters,
            request_body=request_body_type,
            response_type=return_type if return_type and 'void' not in return_type.lower() else "JSON",
            permissions=list(set(permissions)),
            controller=controller_name,
            controller_path=controller_path
        )

        controller.endpoints.append(endpoint)

    return controller if controller.endpoints else None


def parse_all_controllers() -> List[ApiController]:
    """解析所有Controller文件"""
    controllers = []
    
    if not CONTROLLER_DIR.exists():
        print(f"Controller目录不存在: {CONTROLLER_DIR}")
        return controllers

    for java_file in CONTROLLER_DIR.glob("*.java"):
        try:
            content = java_file.read_text(encoding='utf-8')
            controller = extract_controller_info(content, java_file.name)
            if controller:
                controllers.append(controller)
                print(f"解析完成: {controller.name} ({len(controller.endpoints)} 个接口)")
        except Exception as e:
            print(f"解析失败 {java_file.name}: {e}")

    return controllers


# ==================== Flask应用 ====================

app = Flask(__name__, static_folder='api_docs', static_url_path='')
CORS(app)

# 全局缓存
_api_cache = {
    'controllers': None,
    'last_update': None
}


def get_controllers() -> List[ApiController]:
    """获取或解析所有控制器"""
    now = datetime.now()
    
    # 每小时重新解析一次
    if (_api_cache['controllers'] is None or 
        _api_cache['last_update'] is None or
        (now - _api_cache['last_update']).total_seconds() > 3600):
        
        _api_cache['controllers'] = parse_all_controllers()
        _api_cache['last_update'] = now
        print(f"\n已缓存 {len(_api_cache['controllers'])} 个控制器")
    
    return _api_cache['controllers']


@app.route('/')
def index():
    """返回主页面"""
    docs_path = Path(__file__).parent / 'api_docs' / 'index.html'
    if docs_path.exists():
        return send_file(docs_path)
    return generate_main_page()


@app.route('/api/docs')
def api_docs():
    """返回API文档JSON数据"""
    controllers = get_controllers()
    return jsonify({
        "name": "检管家平台 API",
        "version": "1.0.0",
        "description": "政法事业单位智能法治平台接口文档",
        "generatedAt": datetime.now().isoformat(),
        "totalEndpoints": sum(len(c.endpoints) for c in controllers),
        "totalControllers": len(controllers),
        "controllers": [
            {
                "name": c.name,
                "path": c.path,
                "description": c.description,
                "tags": c.tags,
                "endpointCount": len(c.endpoints),
                "endpoints": [
                    {
                        "method": e.method,
                        "path": e.path,
                        "summary": e.summary,
                        "description": e.description,
                        "parameters": [asdict(p) for p in e.parameters],
                        "requestBody": e.request_body,
                        "responseType": e.response_type,
                        "permissions": e.permissions
                    }
                    for e in c.endpoints
                ]
            }
            for c in controllers
        ]
    })


@app.route('/api/controllers')
def api_controllers():
    """返回控制器列表"""
    controllers = get_controllers()
    return jsonify([
        {
            "name": c.name,
            "path": c.path,
            "description": c.description,
            "tags": c.tags,
            "endpointCount": len(c.endpoints)
        }
        for c in controllers
    ])


@app.route('/api/search')
def api_search():
    """搜索API端点"""
    q = request.args.get('q', '').lower()
    controllers = get_controllers()
    
    results = []
    for controller in controllers:
        for endpoint in controller.endpoints:
            if (q in endpoint.summary.lower() or 
                q in endpoint.description.lower() or 
                q in endpoint.path.lower() or
                q in endpoint.method.lower()):
                results.append({
                    "method": endpoint.method,
                    "path": endpoint.path,
                    "summary": endpoint.summary,
                    "controller": controller.name,
                    "tags": controller.tags
                })
    
    return jsonify({
        "query": q,
        "count": len(results),
        "results": results
    })


@app.route('/api/refresh')
def api_refresh():
    """强制刷新API文档"""
    global _api_cache
    _api_cache = {
        'controllers': None,
        'last_update': None
    }
    controllers = get_controllers()
    return jsonify({
        "message": "刷新成功",
        "totalControllers": len(controllers),
        "totalEndpoints": sum(len(c.endpoints) for c in controllers)
    })


@app.route('/api/statistics')
def api_statistics():
    """返回统计信息"""
    controllers = get_controllers()
    
    method_counts = {'GET': 0, 'POST': 0, 'PUT': 0, 'DELETE': 0, 'PATCH': 0}
    total_permissions = 0
    
    for controller in controllers:
        for endpoint in controller.endpoints:
            if endpoint.method in method_counts:
                method_counts[endpoint.method] += 1
            if endpoint.permissions:
                total_permissions += 1
    
    return jsonify({
        "totalControllers": len(controllers),
        "totalEndpoints": sum(len(c.endpoints) for c in controllers),
        "methodCounts": method_counts,
        "requiresPermission": total_permissions,
        "lastUpdate": _api_cache['last_update'].isoformat() if _api_cache['last_update'] else None
    })


@app.route('/api/try', methods=['POST'])
def api_try():
    """
    API调试代理接口
    用于在线测试API接口
    """
    import urllib.request
    import urllib.parse
    
    try:
        request_data = request.get_json()
        if not request_data:
            return jsonify({"error": "请求数据格式错误"}), 400
        
        target_url = request_data.get('targetUrl')
        method = request_data.get('method', 'GET')
        headers = request_data.get('headers', {})
        body = request_data.get('body')
        
        if not target_url:
            return jsonify({"error": "缺少targetUrl参数"}), 400
        
        # 准备请求头
        request_headers = {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
        }
        request_headers.update(headers)
        
        # 准备请求数据
        data = None
        if body and method in ['POST', 'PUT', 'PATCH']:
            if isinstance(body, str):
                data = body.encode('utf-8')
            elif isinstance(body, dict):
                data = json.dumps(body).encode('utf-8')
        
        try:
            # 创建请求
            req = urllib.request.Request(
                target_url,
                data=data,
                headers=request_headers,
                method=method
            )
            
            # 发送请求
            with urllib.request.urlopen(req, timeout=30) as response:
                response_data = response.read()
                
                return Response(
                    response_data,
                    status=response.status,
                    headers={k: v for k, v in response.headers.items() 
                            if k.lower() not in ['content-encoding', 'transfer-encoding', 'content-length']},
                    content_type='application/json'
                )
                
        except urllib.error.HTTPError as e:
            error_body = e.read().decode('utf-8', errors='ignore')
            return Response(
                error_body,
                status=e.code,
                content_type='application/json'
            )
        except urllib.error.URLError as e:
            return jsonify({
                "error": "连接失败",
                "message": str(e.reason),
                "tip": "请确保后端服务正在运行"
            }), 503
        except Exception as e:
            return jsonify({
                "error": "请求失败",
                "message": str(e)
            }), 500
            
    except Exception as e:
        return jsonify({"error": "服务器错误", "message": str(e)}), 500


@app.route('/api/config')
def api_config():
    """获取/设置配置"""
    backend_url = request.args.get('backend_url')
    if backend_url:
        os.environ['BACKEND_URL'] = backend_url
        return jsonify({"message": "配置已更新", "backend_url": backend_url})
    
    return jsonify({
        "backend_url": os.environ.get('BACKEND_URL', 'http://localhost:8080'),
        "controller_count": len(get_controllers()),
        "version": "1.0.0"
    })


def generate_main_page() -> str:
    """生成主页面HTML"""
    return '''
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>检管家平台 - API文档</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link href="https://cdn.jsdelivr.net/npm/font-awesome@6.4.0/css/all.min.css" rel="stylesheet">
    <style>
        @import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap');
        body { font-family: 'Inter', sans-serif; }
        
        .gradient-bg {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        }
        
        .glass-card {
            background: rgba(255, 255, 255, 0.95);
            backdrop-filter: blur(10px);
            border: 1px solid rgba(255, 255, 255, 0.2);
        }
        
        .method-badge {
            min-width: 60px;
            text-align: center;
            padding: 4px 8px;
            border-radius: 4px;
            font-weight: 600;
            font-size: 11px;
            color: white;
        }
        
        .GET { background: #10b981; }
        .POST { background: #3b82f6; }
        .PUT { background: #f59e0b; }
        .DELETE { background: #ef4444; }
        .PATCH { background: #8b5cf6; }
        
        .endpoint-card:hover {
            transform: translateY(-2px);
            box-shadow: 0 10px 40px rgba(0,0,0,0.1);
        }
        
        .loading {
            animation: pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite;
        }
        
        @keyframes pulse {
            0%, 100% { opacity: 1; }
            50% { opacity: 0.5; }
        }
        
        .fade-in {
            animation: fadeIn 0.3s ease-out;
        }
        
        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(10px); }
            to { opacity: 1; transform: translateY(0); }
        }
        
        ::-webkit-scrollbar { width: 8px; height: 8px; }
        ::-webkit-scrollbar-track { background: #f1f1f1; }
        ::-webkit-scrollbar-thumb { background: #c1c1c1; border-radius: 4px; }
        ::-webkit-scrollbar-thumb:hover { background: #a1a1a1; }
    </style>
</head>
<body class="bg-gray-50 min-h-screen">
    <!-- 顶部导航 -->
    <nav class="gradient-bg text-white shadow-lg sticky top-0 z-50">
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
            <div class="flex items-center justify-between h-16">
                <div class="flex items-center gap-3">
                    <i class="fas fa-balance-scale text-2xl"></i>
                    <h1 class="text-xl font-bold">检管家平台 API</h1>
                </div>
                <div class="flex items-center gap-4">
                    <span id="version" class="bg-white/20 px-3 py-1 rounded-full text-sm">v1.0.0</span>
                    <button onclick="refreshDocs()" class="bg-white/20 hover:bg-white/30 px-4 py-2 rounded-lg transition flex items-center gap-2">
                        <i class="fas fa-sync-alt"></i>
                        <span class="hidden sm:inline">刷新</span>
                    </button>
                </div>
            </div>
        </div>
    </nav>

    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <!-- 统计卡片 -->
        <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
            <div class="glass-card rounded-xl p-6 shadow-sm">
                <div class="flex items-center gap-4">
                    <div class="w-12 h-12 bg-blue-100 rounded-lg flex items-center justify-center">
                        <i class="fas fa-cube text-blue-600 text-xl"></i>
                    </div>
                    <div>
                        <div id="controllerCount" class="text-2xl font-bold text-gray-800 loading">-</div>
                        <div class="text-sm text-gray-500">接口模块</div>
                    </div>
                </div>
            </div>
            <div class="glass-card rounded-xl p-6 shadow-sm">
                <div class="flex items-center gap-4">
                    <div class="w-12 h-12 bg-green-100 rounded-lg flex items-center justify-center">
                        <i class="fas fa-plug text-green-600 text-xl"></i>
                    </div>
                    <div>
                        <div id="endpointCount" class="text-2xl font-bold text-gray-800 loading">-</div>
                        <div class="text-sm text-gray-500">API接口</div>
                    </div>
                </div>
            </div>
            <div class="glass-card rounded-xl p-6 shadow-sm">
                <div class="flex items-center gap-4">
                    <div class="w-12 h-12 bg-purple-100 rounded-lg flex items-center justify-center">
                        <i class="fas fa-lock text-purple-600 text-xl"></i>
                    </div>
                    <div>
                        <div id="permissionCount" class="text-2xl font-bold text-gray-800 loading">-</div>
                        <div class="text-sm text-gray-500">需授权</div>
                    </div>
                </div>
            </div>
            <div class="glass-card rounded-xl p-6 shadow-sm">
                <div class="flex items-center gap-4">
                    <div class="w-12 h-12 bg-orange-100 rounded-lg flex items-center justify-center">
                        <i class="fas fa-clock text-orange-600 text-xl"></i>
                    </div>
                    <div>
                        <div id="lastUpdate" class="text-sm font-medium text-gray-800 loading">-</div>
                        <div class="text-sm text-gray-500">更新时间</div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 搜索框 -->
        <div class="relative mb-8">
            <i class="fas fa-search absolute left-4 top-1/2 -translate-y-1/2 text-gray-400"></i>
            <input type="text" id="searchInput" placeholder="搜索接口名称、路径或描述..." 
                   class="w-full pl-12 pr-4 py-4 rounded-xl border border-gray-200 focus:border-blue-500 focus:ring-2 focus:ring-blue-200 transition outline-none text-lg">
        </div>

        <!-- 方法统计 -->
        <div class="flex flex-wrap gap-3 mb-8">
            <button onclick="filterByMethod(null)" class="method-filter active px-4 py-2 rounded-full bg-gray-800 text-white transition">
                全部
            </button>
            <button onclick="filterByMethod('GET')" class="method-filter px-4 py-2 rounded-full bg-green-500 text-white transition hover:bg-green-600">
                GET <span id="getCount" class="ml-1 opacity-75">-</span>
            </button>
            <button onclick="filterByMethod('POST')" class="method-filter px-4 py-2 rounded-full bg-blue-500 text-white transition hover:bg-blue-600">
                POST <span id="postCount" class="ml-1 opacity-75">-</span>
            </button>
            <button onclick="filterByMethod('PUT')" class="method-filter px-4 py-2 rounded-full bg-yellow-500 text-white transition hover:bg-yellow-600">
                PUT <span id="putCount" class="ml-1 opacity-75">-</span>
            </button>
            <button onclick="filterByMethod('DELETE')" class="method-filter px-4 py-2 rounded-full bg-red-500 text-white transition hover:bg-red-600">
                DELETE <span id="deleteCount" class="ml-1 opacity-75">-</span>
            </button>
        </div>

        <!-- API列表 -->
        <div id="apiList" class="space-y-6">
            <div class="text-center py-12 text-gray-500">
                <i class="fas fa-spinner fa-spin text-4xl mb-4"></i>
                <p>正在加载API文档...</p>
            </div>
        </div>
    </div>

    <!-- 详情模态框 -->
    <div id="detailModal" class="fixed inset-0 bg-black/50 hidden items-center justify-center z-50 p-4">
        <div class="bg-white rounded-2xl max-w-2xl w-full max-h-[90vh] overflow-auto">
            <div class="sticky top-0 bg-white border-b px-6 py-4 flex items-center justify-between">
                <h3 id="modalTitle" class="text-lg font-bold">接口详情</h3>
                <button onclick="closeModal()" class="text-gray-400 hover:text-gray-600">
                    <i class="fas fa-times text-xl"></i>
                </button>
            </div>
            <div id="modalContent" class="p-6">
                <!-- 动态内容 -->
            </div>
        </div>
    </div>

    <!-- 提示信息 -->
    <div id="toast" class="fixed bottom-4 right-4 bg-gray-800 text-white px-6 py-3 rounded-lg shadow-lg hidden">
        <span id="toastMessage"></span>
    </div>

    <script>
        let apiData = { controllers: [] };
        let currentFilter = null;
        let searchQuery = '';

        // 初始化
        document.addEventListener('DOMContentLoaded', () => {
            loadApiDocs();
            document.getElementById('searchInput').addEventListener('input', debounce(handleSearch, 300));
        });

        // 加载API文档
        async function loadApiDocs() {
            try {
                const response = await fetch('/api/docs');
                apiData = await response.json();
                updateStatistics();
                renderApiList();
            } catch (error) {
                showToast('加载失败: ' + error.message);
            }
        }

        // 更新统计
        function updateStatistics() {
            const getCount = apiData.controllers.reduce((sum, c) => 
                sum + c.endpoints.filter(e => e.method === 'GET').length, 0);
            const postCount = apiData.controllers.reduce((sum, c) => 
                sum + c.endpoints.filter(e => e.method === 'POST').length, 0);
            const putCount = apiData.controllers.reduce((sum, c) => 
                sum + c.endpoints.filter(e => e.method === 'PUT').length, 0);
            const deleteCount = apiData.controllers.reduce((sum, c) => 
                sum + c.endpoints.filter(e => e.method === 'DELETE').length, 0);
            
            document.getElementById('controllerCount').textContent = apiData.totalControllers;
            document.getElementById('controllerCount').classList.remove('loading');
            document.getElementById('endpointCount').textContent = apiData.totalEndpoints;
            document.getElementById('endpointCount').classList.remove('loading');
            
            const permCount = apiData.controllers.reduce((sum, c) => 
                sum + c.endpoints.filter(e => e.permissions && e.permissions.length > 0).length, 0);
            document.getElementById('permissionCount').textContent = permCount;
            document.getElementById('permissionCount').classList.remove('loading');
            
            const lastUpdate = new Date(apiData.generatedAt);
            document.getElementById('lastUpdate').textContent = lastUpdate.toLocaleString('zh-CN');
            document.getElementById('lastUpdate').classList.remove('loading');
            
            document.getElementById('getCount').textContent = getCount;
            document.getElementById('postCount').textContent = postCount;
            document.getElementById('putCount').textContent = putCount;
            document.getElementById('deleteCount').textContent = deleteCount;
        }

        // 渲染API列表
        function renderApiList() {
            const container = document.getElementById('apiList');
            let html = '';
            
            apiData.controllers.forEach((controller, ci) => {
                const filteredEndpoints = controller.endpoints.filter(e => {
                    const matchMethod = !currentFilter || e.method === currentFilter;
                    const matchSearch = !searchQuery || 
                        e.summary.toLowerCase().includes(searchQuery) ||
                        e.path.toLowerCase().includes(searchQuery) ||
                        e.description.toLowerCase().includes(searchQuery);
                    return matchMethod && matchSearch;
                });
                
                if (filteredEndpoints.length === 0 && searchQuery) return;
                
                const icon = getControllerIcon(controller.name);
                html += `
                    <div class="glass-card rounded-xl overflow-hidden fade-in" style="animation-delay: ${ci * 50}ms">
                        <div class="bg-gray-50 px-6 py-4 flex items-center gap-3 border-b cursor-pointer" onclick="toggleSection(this)">
                            <i class="${icon} text-blue-600"></i>
                            <h2 class="text-lg font-semibold flex-1">${controller.name}</h2>
                            <span class="bg-blue-100 text-blue-700 px-3 py-1 rounded-full text-sm font-medium">${controller.endpoints.length} 个接口</span>
                            <i class="fas fa-chevron-down text-gray-400 transition-transform"></i>
                        </div>
                        <div class="section-content">
                            ${controller.description ? `<p class="px-6 py-3 text-gray-600 text-sm border-b">${controller.description}</p>` : ''}
                            ${filteredEndpoints.map((endpoint, i) => renderEndpoint(endpoint, i)).join('')}
                            ${filteredEndpoints.length === 0 ? '<p class="px-6 py-4 text-gray-400 text-sm">没有匹配的接口</p>' : ''}
                        </div>
                    </div>
                `;
            });
            
            if (!html) {
                html = `
                    <div class="text-center py-12 text-gray-500">
                        <i class="fas fa-search text-4xl mb-4"></i>
                        <p>没有找到匹配的API接口</p>
                    </div>
                `;
            }
            
            container.innerHTML = html;
        }

        function renderEndpoint(endpoint, index) {
            const permissionsHtml = endpoint.permissions && endpoint.permissions.length > 0
                ? endpoint.permissions.map(p => `<span class="bg-red-100 text-red-700 px-2 py-0.5 rounded text-xs">${p}</span>`).join('')
                : '';
            
            const paramsHtml = endpoint.parameters && endpoint.parameters.length > 0
                ? `<div class="mt-3">
                    <div class="text-xs font-semibold text-gray-500 uppercase mb-2">参数</div>
                    <table class="w-full text-sm">
                        <thead>
                            <tr class="text-left text-gray-500">
                                <th class="pb-2 font-medium">名称</th>
                                <th class="pb-2 font-medium">类型</th>
                                <th class="pb-2 font-medium">必填</th>
                                <th class="pb-2 font-medium">说明</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${endpoint.parameters.map(p => `
                                <tr class="border-t border-gray-100">
                                    <td class="py-2 font-mono text-blue-600">${p.name}</td>
                                    <td class="py-2 font-mono text-purple-600">${p.param_type}</td>
                                    <td class="py-2">${p.required ? '<span class="text-red-500">是</span>' : '<span class="text-gray-400">否</span>'}</td>
                                    <td class="py-2 text-gray-600">${p.description}</td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                   </div>`
                : '';
            
            const requestBodyHtml = endpoint.requestBody
                ? `<div class="mt-3">
                    <div class="text-xs font-semibold text-gray-500 uppercase mb-1">请求体</div>
                    <code class="block bg-gray-100 p-2 rounded text-purple-600 text-sm">${endpoint.requestBody}</code>
                   </div>`
                : '';
            
            return `
                <div class="endpoint-card px-6 py-4 border-b border-gray-100 last:border-0 hover:bg-gray-50 transition cursor-pointer" onclick="showDetail(${index})">
                    <div class="flex items-center gap-3">
                        <span class="method-badge ${endpoint.method}">${endpoint.method}</span>
                        <code class="flex-1 font-mono text-sm">${endpoint.path}</code>
                    </div>
                    <div class="mt-2 flex items-center gap-3">
                        <span class="text-gray-700">${endpoint.summary}</span>
                        ${permissionsHtml}
                    </div>
                    ${paramsHtml}
                    ${requestBodyHtml}
                </div>
            `;
        }

        function getControllerIcon(name) {
            const icons = {
                'Auth': 'fas fa-lock', 'User': 'fas fa-user', 'Case': 'fas fa-briefcase',
                'TimeLimit': 'fas fa-clock', 'Assessment': 'fas fa-chart-bar', 'Summary': 'fas fa-file-alt',
                'Indicator': 'fas fa-tasks', 'Document': 'fas fa-file', 'Dashboard': 'fas fa-desktop',
                'AIAssistant': 'fas fa-robot', 'CardFill': 'fas fa-clipboard-list', 'Todo': 'fas fa-check-circle',
                'Evaluation': 'fas fa-clipboard-check', 'FrequentIssue': 'fas fa-exclamation-triangle',
                'DataCockpit': 'fas fa-chart-pie', 'Message': 'fas fa-envelope', 'CaseAsset': 'fas fa-gem',
                'CaseSummary': 'fas fa-file-contract', 'CasePanorama': 'fas fa-cube'
            };
            for (const [key, icon] of Object.entries(icons)) {
                if (name.toLowerCase().includes(key.toLowerCase())) return icon;
            }
            return 'fas fa-cube';
        }

        function toggleSection(header) {
            const content = header.nextElementSibling;
            const chevron = header.querySelector('.fa-chevron-down');
            if (content.style.display === 'none') {
                content.style.display = 'block';
                chevron.style.transform = 'rotate(0deg)';
            } else {
                content.style.display = 'none';
                chevron.style.transform = 'rotate(-90deg)';
            }
        }

        function showDetail(index) {
            // 找到对应的endpoint
            let targetEndpoint = null;
            let targetController = null;
            for (const controller of apiData.controllers) {
                for (const endpoint of controller.endpoints) {
                    if (!targetEndpoint) {
                        targetEndpoint = endpoint;
                        targetController = controller;
                    }
                }
            }
            
            if (!targetEndpoint) return;
            
            const modal = document.getElementById('detailModal');
            const title = document.getElementById('modalTitle');
            const content = document.getElementById('modalContent');
            
            title.textContent = targetEndpoint.summary;
            content.innerHTML = `
                <div class="space-y-4">
                    <div class="flex items-center gap-3">
                        <span class="method-badge ${targetEndpoint.method} text-base px-4 py-2">${targetEndpoint.method}</span>
                        <code class="text-lg font-mono">${targetEndpoint.path}</code>
                    </div>
                    
                    <div class="bg-gray-50 rounded-lg p-4">
                        <h4 class="font-semibold mb-2">接口说明</h4>
                        <p class="text-gray-600">${targetEndpoint.description || '无'}</p>
                    </div>
                    
                    ${targetEndpoint.parameters && targetEndpoint.parameters.length > 0 ? `
                        <div>
                            <h4 class="font-semibold mb-2">请求参数</h4>
                            <div class="border rounded-lg overflow-hidden">
                                <table class="w-full text-sm">
                                    <thead class="bg-gray-50">
                                        <tr>
                                            <th class="text-left p-3">参数名</th>
                                            <th class="text-left p-3">类型</th>
                                            <th class="text-left p-3">必填</th>
                                            <th class="text-left p-3">说明</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        ${targetEndpoint.parameters.map(p => `
                                            <tr class="border-t">
                                                <td class="p-3 font-mono text-blue-600">${p.name}</td>
                                                <td class="p-3 font-mono text-purple-600">${p.param_type}</td>
                                                <td class="p-3">${p.required ? '<span class="text-red-500">必填</span>' : '<span class="text-gray-400">可选</span>'}</td>
                                                <td class="p-3">${p.description}</td>
                                            </tr>
                                        `).join('')}
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    ` : ''}
                    
                    ${targetEndpoint.requestBody ? `
                        <div>
                            <h4 class="font-semibold mb-2">请求体</h4>
                            <pre class="bg-gray-900 text-green-400 p-4 rounded-lg overflow-x-auto"><code>${targetEndpoint.requestBody}</code></pre>
                        </div>
                    ` : ''}
                    
                    ${targetEndpoint.permissions && targetEndpoint.permissions.length > 0 ? `
                        <div>
                            <h4 class="font-semibold mb-2">权限要求</h4>
                            <div class="flex gap-2">
                                ${targetEndpoint.permissions.map(p => `<span class="bg-red-100 text-red-700 px-3 py-1 rounded-full text-sm">${p}</span>`).join('')}
                            </div>
                        </div>
                    ` : ''}
                    
                    <div>
                        <h4 class="font-semibold mb-2">响应类型</h4>
                        <code class="bg-gray-100 px-3 py-2 rounded text-purple-600">${targetEndpoint.responseType}</code>
                    </div>
                    
                    <div class="flex gap-2 pt-4 border-t">
                        <span class="bg-green-100 text-green-700 px-3 py-1 rounded text-sm">200 成功</span>
                        <span class="bg-red-100 text-red-700 px-3 py-1 rounded text-sm">400 参数错误</span>
                        <span class="bg-red-100 text-red-700 px-3 py-1 rounded text-sm">401 未授权</span>
                        <span class="bg-red-100 text-red-700 px-3 py-1 rounded text-sm">403 权限不足</span>
                    </div>
                </div>
            `;
            
            modal.classList.remove('hidden');
            modal.classList.add('flex');
        }

        function closeModal() {
            const modal = document.getElementById('detailModal');
            modal.classList.add('hidden');
            modal.classList.remove('flex');
        }

        function filterByMethod(method) {
            currentFilter = method;
            document.querySelectorAll('.method-filter').forEach(btn => {
                if (method === null) {
                    btn.classList.toggle('bg-gray-800', true);
                } else {
                    btn.classList.toggle('bg-' + method.toLowerCase() + '-500', true);
                }
            });
            renderApiList();
        }

        function handleSearch() {
            searchQuery = document.getElementById('searchInput').value.toLowerCase();
            renderApiList();
        }

        async function refreshDocs() {
            try {
                const response = await fetch('/api/refresh');
                const data = await response.json();
                await loadApiDocs();
                showToast(`刷新成功! ${data.totalControllers} 个模块, ${data.totalEndpoints} 个接口`);
            } catch (error) {
                showToast('刷新失败: ' + error.message);
            }
        }

        function showToast(message) {
            const toast = document.getElementById('toast');
            document.getElementById('toastMessage').textContent = message;
            toast.classList.remove('hidden');
            setTimeout(() => toast.classList.add('hidden'), 3000);
        }

        function debounce(func, wait) {
            let timeout;
            return function executedFunction(...args) {
                const later = () => {
                    clearTimeout(timeout);
                    func(...args);
                };
                clearTimeout(timeout);
                timeout = setTimeout(later, wait);
            };
        }
        
        // 点击模态框外部关闭
        document.getElementById('detailModal').addEventListener('click', (e) => {
            if (e.target === e.currentTarget) closeModal();
        });
    </script>
</body>
</html>
'''


def create_app():
    """创建Flask应用"""
    return app


if __name__ == '__main__':
    print("=" * 60)
    print("检管家平台 - API文档服务器")
    print("=" * 60)
    print("\n启动服务...")
    print("访问地址: http://localhost:5000")
    print("按 Ctrl+C 停止服务")
    print("=" * 60)
    
    app.run(host='0.0.0.0', port=5000, debug=True)
