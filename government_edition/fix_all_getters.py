"""
全面修复Entity类：确保每个字段都有getter和setter，正确处理布尔类型的is前缀
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

def camel_case(name):
    """下划线转驼峰，支持 is_ 前缀"""
    if name.startswith('is_'):
        return 'is' + ''.join(part.capitalize() for part in name[3:].split('_'))
    return ''.join(part.capitalize() for part in name.split('_'))

def get_method_name(ftype, fname):
    """生成getter方法名"""
    cap = camel_case(fname)
    # 判断是否为布尔类型
    is_bool = ftype.lower() in ('boolean', 'java.lang.boolean', 'boolean', 'java.lang.Boolean', 'Boolean')
    # 如果字段名以is开头且是布尔类型，保持is前缀
    if fname.startswith('is') and is_bool:
        return fname  # 直接使用字段名作为getter名（如 isActive）
    return ('is' if is_bool else 'get') + cap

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
            fields.append((ftype, fname, m.start(), m.end()))

        if not fields:
            continue

        # 检查每个字段是否有对应的getter
        missing_getters = []
        for ftype, fname, start, end in fields:
            expected_getter = get_method_name(ftype, fname)
            # 在类体中查找是否存在这个getter
            if not re.search(rf'public\s+{ftype}\s+{expected_getter}\s*\(', content):
                missing_getters.append((ftype, fname, expected_getter))

        if missing_getters:
            # 在类结束前插入缺失的getter/setter
            last_brace = content.rfind('\n}')
            if last_brace == -1:
                print(f"[ERR] 找不到}} : {filename}")
                continue

            new_methods = []
            for ftype, fname, getter_name in missing_getters:
                # 生成getter
                if fname.startswith('is') and ftype.lower() in ('boolean', 'java.lang.boolean', 'Boolean', 'java.lang.Boolean'):
                    # 特殊处理 isXxx 布尔字段
                    new_methods.append(f"    public {ftype} {getter_name}() {{")
                    new_methods.append(f"        return this.{fname};")
                    new_methods.append(f"    }}")
                else:
                    new_methods.append(f"    public {ftype} {getter_name}() {{")
                    new_methods.append(f"        return this.{fname};")
                    new_methods.append(f"    }}")
                new_methods.append("")
                # 生成setter
                cap = camel_case(fname)
                new_methods.append(f"    public void set{cap}({ftype} {fname}) {{")
                new_methods.append(f"        this.{fname} = {fname};")
                new_methods.append(f"    }}")
                new_methods.append("")

            methods_code = "\n".join(new_methods)
            new_content = content[:last_brace] + "\n" + methods_code + "\n}\n"
            with open(filepath, 'w', encoding='utf-8') as f:
                f.write(new_content)
            print(f"[FIX] {filename}: 补充了 {len(missing_getters)} 个getter")
        else:
            print(f"[OK] {filename}")

print("\n完成！")
