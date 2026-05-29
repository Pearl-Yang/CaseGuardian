"""
最终修复所有Entity类的getter/setter
确保命名完全符合Java Bean规范
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

def proper_case(name):
    """下划线转驼峰，首字母大写"""
    return ''.join(part.capitalize() for part in name.split('_'))

def get_getter_name(ftype, fname):
    """生成正确的getter名"""
    parts = fname.split('_')
    # 处理布尔类型
    is_bool = ftype.lower() in ('boolean', 'java.lang.boolean', 'boolean', 'java.lang.Boolean', 'Boolean')
    if parts[0] == 'is' and is_bool:
        # is_active -> isActive()
        return 'is' + ''.join(p.capitalize() for p in parts[1:])
    else:
        return ('is' if is_bool else 'get') + proper_case(fname)

def get_setter_name(fname):
    """生成正确的setter名"""
    parts = fname.split('_')
    if parts[0] == 'is':
        # is_active -> setIsActive
        return 'setIs' + ''.join(p.capitalize() for p in parts[1:])
    else:
        return 'set' + proper_case(fname)

for root, dirs, files in os.walk(entity_dir):
    for filename in files:
        if not filename.endswith('.java'):
            continue
        filepath = os.path.join(root, filename)
        with open(filepath, 'r', encoding='utf-8') as f:
            content = f.read()

        # 提取所有字段
        fields = []
        for m in re.finditer(r'private\s+([\w<>\[\],\s]+)\s+(\w+)\s*[;=]', content):
            ftype = m.group(1).strip()
            fname = m.group(2).strip()
            fields.append((ftype, fname))

        if not fields:
            continue

        # 提取现有getter/setter
        existing_getters = set()
        existing_setters = set()
        for m in re.finditer(r'public\s+[\w<>\[\],\s]+\s+(get\w+|is\w+)\s*\(', content):
            existing_getters.add(m.group(1))
        for m in re.finditer(r'public\s+void\s+(set\w+)\s*\(', content):
            existing_setters.add(m.group(1))

        # 生成缺失的getter/setter
        missing_getters = []
        missing_setters = []
        for ftype, fname in fields:
            exp_getter = get_getter_name(ftype, fname)
            exp_setter = get_setter_name(fname)
            if exp_getter not in existing_getters:
                missing_getters.append((ftype, fname, exp_getter))
            if exp_setter not in existing_setters:
                missing_setters.append((fname, exp_setter, ftype))

        if missing_getters or missing_setters:
            # 在类结束前插入
            last_brace = content.rfind('\n}')
            if last_brace == -1:
                print(f"[ERR] 找不到}} : {filename}")
                continue

            new_code = []
            for ftype, fname, gname in missing_getters:
                # 参数为空
                new_code.append(f'    public {ftype} {gname}() {{')
                new_code.append(f'        return this.{fname};')
                new_code.append(f'    }}')
                new_code.append('')

            for fname, sname, ftype in missing_setters:
                cap = proper_case(fname) if not fname.startswith('is') else 'Is' + ''.join(p.capitalize() for p in fname.split('_')[1:])
                new_code.append(f'    public void {sname}({ftype} {fname}) {{')
                new_code.append(f'        this.{fname} = {fname};')
                new_code.append(f'    }}')
                new_code.append('')

            new_content = content[:last_brace] + '\n' + '\n'.join(new_code) + '\n}\n'
            with open(filepath, 'w', encoding='utf-8') as f:
                f.write(new_content)
            print(f"[FIX] {filename}: +{len(missing_getters)} getter, +{len(missing_setters)} setter")
        else:
            print(f"[OK] {filename}")

print("\n完成")
