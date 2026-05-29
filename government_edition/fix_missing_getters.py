"""
检查并修复Entity类中缺失的getter/setter
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

def get_java_type(raw):
    return raw.strip()

def get_camel(name):
    return ''.join(part.capitalize() for part in name.split('_'))

def gen_getter(ftype, fname):
    cap = get_camel(fname)
    is_bool = ftype.lower() in ('boolean', 'java.lang.boolean', 'Boolean', 'java.lang.Boolean')
    prefix = 'is' if is_bool and not fname.startswith('is') else 'get'
    return f"    public {ftype} {prefix}{cap}() {{\n        return this.{fname};\n    }}\n"

def gen_setter(ftype, fname):
    cap = get_camel(fname)
    return f"    public void set{cap}({ftype} {fname}) {{\n        this.{fname} = {fname};\n    }}\n"

for root, dirs, files in os.walk(entity_dir):
    for filename in files:
        if not filename.endswith('.java'):
            continue
        filepath = os.path.join(root, filename)
        with open(filepath, 'r', encoding='utf-8') as f:
            content = f.read()
        # 检查是否已有getter
        if re.search(r'public\s+\w+\s+get\w+\s*\(', content):
            # 提取字段检查是否有遗漏
            fields = re.findall(r'private\s+([\w<>\[\],\s]+)\s+(\w+)\s*[;=]', content)
            missing = []
            for ftype, fname in fields:
                cap = get_camel(fname)
                # 构造getter名
                is_bool = ftype.lower() in ('boolean', 'java.lang.boolean', 'Boolean', 'java.lang.Boolean')
                prefix = 'is' if is_bool and not fname.startswith('is') else 'get'
                getter_name = f"{prefix}{cap}"
                # 检查是否存在这个getter
                if not re.search(rf'public\s+{ftype}\s+{getter_name}\s*\(', content):
                    missing.append((ftype, fname))
            if missing:
                # 在最后一个}前插入
                last_brace = content.rfind('\n}')
                if last_brace != -1:
                    methods = []
                    for ftype, fname in missing:
                        methods.append(gen_getter(ftype, fname))
                        methods.append(gen_setter(ftype, fname))
                    new_content = content[:last_brace] + "\n" + "\n".join(methods) + "\n}\n"
                    with open(filepath, 'w', encoding='utf-8') as f:
                        f.write(new_content)
                    print(f"[FIX] {filename}: 补充了 {len(missing)} 个getter/setter")
            else:
                print(f"[OK] {filename}: 完整")
        else:
            print(f"[SKIP] 无getter: {filename}")

print("\n完成")
