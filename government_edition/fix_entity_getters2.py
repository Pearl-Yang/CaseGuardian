"""
为Entity类重新生成getter/setter，确保命名正确
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

def camel_case(name):
    """下划线转驼峰"""
    return ''.join(part.capitalize() for part in name.split('_'))

def get_setter_name(fname):
    """生成setter方法名，正确处理is_前缀"""
    parts = fname.split('_')
    if parts[0] == 'is':
        # 去掉is前缀，但setter仍用setIs
        cap = ''.join(part.capitalize() for part in parts[1:])
        return f"setIs{cap}"
    else:
        cap = camel_case(fname)
        return f"set{cap}"

def get_getter_name(ftype, fname):
    """生成getter方法名"""
    parts = fname.split('_')
    if parts[0] == 'is':
        cap = ''.join(part.capitalize() for part in parts[1:])
        return f"is{cap}" if ftype.lower() in ('boolean', 'java.lang.boolean', 'boolean', 'java.lang.Boolean', 'Boolean') else f"get{cap}"
    else:
        cap = camel_case(fname)
        return f"{'is' if ftype.lower() in ('boolean', 'java.lang.boolean', 'boolean', 'java.lang.Boolean', 'Boolean') else 'get'}{cap}"

targets = [
    'QualityRule.java',
    'QualityIssue.java',
    'PreEvaluationTask.java',
    'CaseTimeLimit.java',
    'ValueDictionary.java',
    'AssessmentIndicator.java',
    'DocumentTypeConfig.java',
    'AssessmentDetail.java',
    'TodoItem.java',
    'CaseTimeNode.java',
    'CaseStage.java',
    'CaseCardConfig.java',
]

for filename in targets:
    filepath = os.path.join(entity_dir, filename)
    if not os.path.exists(filepath):
        print(f"[SKIP] {filename}")
        continue

    with open(filepath, 'r', encoding='utf-8') as f:
        lines = f.readlines()

    # 提取字段和现有getter/setter
    fields = []
    field_names = set()
    for i, line in enumerate(lines):
        m = re.match(r'\s*private\s+([\w<>\[\],\s]+)\s+(\w+)\s*[;=]', line)
        if m:
            ftype = m.group(1).strip()
            fname = m.group(2).strip()
            fields.append((ftype, fname, i))
            field_names.add(fname)

    # 提取现有的getter/setter
    existing_getters = set()
    existing_setters = set()
    for i, line in enumerate(lines):
        m_get = re.match(r'\s*public\s+[\w<>\[\],\s]+\s+(get\w+)\s*\(', line)
        m_set = re.match(r'\s*public\s+void\s+(set\w+)\s*\(', line)
        if m_get:
            existing_getters.add(m_get.group(1))
        if m_set:
            existing_setters.add(m_set.group(1))

    # 生成缺失的getter/setter
    new_methods = []
    for ftype, fname, _ in fields:
        gname = get_getter_name(ftype, fname)
        sname = get_setter_name(fname)
        if gname not in existing_getters:
            # 生成getter
            if fname.startswith('is') and ftype.lower() in ('boolean', 'java.lang.boolean', 'boolean', 'java.lang.Boolean', 'Boolean'):
                new_methods.append(f"    public {ftype} {gname}() {{\n        return this.{fname};\n    }}\n")
            else:
                new_methods.append(f"    public {ftype} {gname}() {{\n        return this.{fname};\n    }}\n")
        if sname not in existing_setters:
            cap = camel_case(fname) if not fname.startswith('is') else ''.join(p.capitalize() for p in fname.split('_')[1:])
            new_methods.append(f"    public void set{cap}({ftype} {fname}) {{\n        this.{fname} = {fname};\n    }}\n")

    if new_methods:
        # 在最后一个}前插入
        last_brace = -1
        for i in range(len(lines)-1, -1, -1):
            if lines[i].strip() == '}':
                last_brace = i
                break
        if last_brace != -1:
            # 插入新方法
            lines.insert(last_brace, '\n'.join(new_methods) + '\n')
            with open(filepath, 'w', encoding='utf-8') as f:
                f.writelines(lines)
            print(f"[FIX] {filename}: 添加了 {len(new_methods)} 个方法")
        else:
            print(f"[ERR] 未找到类结束: {filename}")
    else:
        print(f"[OK] {filename} 完整")

print("\n完成")
