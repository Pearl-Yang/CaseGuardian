#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
JianGuanJia Legal Platform - Flask API Documentation Server
Serves the generated API documentation with live reload capability
"""

import os
import sys
import webbrowser
import threading
from pathlib import Path
from flask import Flask, send_from_directory, jsonify, request
from datetime import datetime
import json

# Project paths
PROJECT_ROOT = Path(r"D:\ProjectSpace\LawyerAssistant")
API_DOCS_DIR = PROJECT_ROOT / "government_edition" / "api_docs"
JSON_DATA_FILE = API_DOCS_DIR / "api.json"

app = Flask(__name__, static_folder=str(API_DOCS_DIR))


def load_api_data():
    """Load API data from JSON file"""
    if JSON_DATA_FILE.exists():
        with open(JSON_DATA_FILE, 'r', encoding='utf-8') as f:
            return json.load(f)
    return None


@app.route('/')
def index():
    """Serve the main documentation page"""
    return send_from_directory(API_DOCS_DIR, 'index.html')


@app.route('/api.json')
def api_json():
    """Serve the API data as JSON"""
    return send_from_directory(API_DOCS_DIR, 'api.json')


@app.route('/api/endpoints')
def endpoints():
    """Get all endpoints with optional filtering"""
    data = load_api_data()
    if not data:
        return jsonify({"error": "API data not found"}), 404
    
    # Get query parameters for filtering
    method = request.args.get('method')
    controller = request.args.get('controller')
    tag = request.args.get('tag')
    search = request.args.get('search')
    
    results = []
    for ctrl in data.get('controllers', []):
        # Filter by controller
        if controller and controller.lower() not in ctrl['name'].lower():
            continue
        
        # Filter by tag
        if tag and tag.lower() not in ctrl.get('tags', '').lower():
            continue
        
        for endpoint in ctrl.get('endpoints', []):
            # Filter by method
            if method and endpoint['method'].upper() != method.upper():
                continue
            
            # Filter by search term
            if search:
                search_lower = search.lower()
                in_summary = search_lower in endpoint.get('summary', '').lower()
                in_desc = search_lower in endpoint.get('description', '').lower()
                in_path = search_lower in endpoint.get('path', '').lower()
                if not (in_summary or in_desc or in_path):
                    continue
            
            # Add controller info to endpoint
            endpoint_copy = endpoint.copy()
            endpoint_copy['controller'] = ctrl['name']
            endpoint_copy['controllerPath'] = ctrl['path']
            results.append(endpoint_copy)
    
    return jsonify({
        "total": len(results),
        "data": results,
        "filters": {
            "method": method,
            "controller": controller,
            "tag": tag,
            "search": search
        }
    })


@app.route('/api/controllers')
def controllers():
    """Get all controllers"""
    data = load_api_data()
    if not data:
        return jsonify({"error": "API data not found"}), 404
    
    result = []
    for ctrl in data.get('controllers', []):
        result.append({
            "name": ctrl['name'],
            "path": ctrl['path'],
            "description": ctrl.get('description', ''),
            "tags": ctrl.get('tags', ''),
            "endpointCount": len(ctrl.get('endpoints', []))
        })
    
    return jsonify({
        "total": len(result),
        "data": result
    })


@app.route('/api/controller/<name>')
def controller_detail(name):
    """Get details for a specific controller"""
    data = load_api_data()
    if not data:
        return jsonify({"error": "API data not found"}), 404
    
    for ctrl in data.get('controllers', []):
        if ctrl['name'].lower() == name.lower():
            return jsonify(ctrl)
    
    return jsonify({"error": "Controller not found"}), 404


@app.route('/api/endpoint/<path:path>')
def endpoint_detail(path):
    """Get details for a specific endpoint (by path and method)"""
    data = load_api_data()
    if not data:
        return jsonify({"error": "API data not found"}), 404
    
    method = request.args.get('method', 'GET').upper()
    
    for ctrl in data.get('controllers', []):
        for endpoint in ctrl.get('endpoints', []):
            full_path = ctrl['path'] + endpoint['path']
            if method == endpoint['method'].upper():
                endpoint_copy = endpoint.copy()
                endpoint_copy['controller'] = ctrl['name']
                endpoint_copy['controllerPath'] = ctrl['path']
                endpoint_copy['fullPath'] = full_path
                return jsonify(endpoint_copy)
    
    return jsonify({"error": "Endpoint not found"}), 404


@app.route('/api/stats')
def stats():
    """Get API documentation statistics"""
    data = load_api_data()
    if not data:
        return jsonify({"error": "API data not found"}), 404
    
    total_endpoints = 0
    total_controllers = len(data.get('controllers', []))
    method_counts = {'GET': 0, 'POST': 0, 'PUT': 0, 'DELETE': 0, 'PATCH': 0}
    protected_count = 0
    
    for ctrl in data.get('controllers', []):
        total_endpoints += len(ctrl.get('endpoints', []))
        for endpoint in ctrl.get('endpoints', []):
            method = endpoint['method'].upper()
            if method in method_counts:
                method_counts[method] += 1
            if endpoint.get('permissions'):
                protected_count += 1
    
    return jsonify({
        "totalControllers": total_controllers,
        "totalEndpoints": total_endpoints,
        "protectedEndpoints": protected_count,
        "methodCounts": method_counts,
        "generatedAt": data.get('generatedAt'),
        "version": data.get('version')
    })


@app.route('/api/regenerate')
def regenerate():
    """Regenerate API documentation"""
    try:
        # Run the generator script
        generator_path = PROJECT_ROOT / "government_edition" / "generate_api_docs.py"
        os.system(f'python "{generator_path}"')
        return jsonify({"success": True, "message": "Documentation regenerated"})
    except Exception as e:
        return jsonify({"success": False, "error": str(e)}), 500


@app.route('/static/<path:filename>')
def static_files(filename):
    """Serve static files"""
    return send_from_directory(API_DOCS_DIR, filename)


def open_browser():
    """Open the browser after a short delay"""
    import time
    time.sleep(1)
    webbrowser.open('http://127.0.0.1:5000')


def main():
    print("=" * 60)
    print("QingLang Legal Platform - API Documentation Server")
    print("=" * 60)
    
    # Check if API docs exist
    if not API_DOCS_DIR.exists():
        print(f"\nError: API docs directory not found: {API_DOCS_DIR}")
        print("Please run generate_api_docs.py first to generate the documentation.")
        sys.exit(1)
    
    index_file = API_DOCS_DIR / "index.html"
    if not index_file.exists():
        print(f"\nError: index.html not found. Please run generate_api_docs.py first.")
        sys.exit(1)
    
    print(f"\nAPI Documentation: {index_file}")
    print(f"JSON Data: {JSON_DATA_FILE}")
    print("\nStarting server...")
    print("Open http://127.0.0.1:5000 in your browser")
    print("Press Ctrl+C to stop the server")
    print("=" * 60)
    
    # Open browser in a new thread
    threading.Thread(target=open_browser, daemon=True).start()
    
    # Run Flask app
    app.run(host='127.0.0.1', port=5000, debug=True)


if __name__ == '__main__':
    main()
