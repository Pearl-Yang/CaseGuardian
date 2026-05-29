"""
批量处理 Entity 类：删除@Data，添加显式getter/setter
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

def to_camel_case(s):
    """将下划线格式转为驼峰命名"""
    return ''.join(word.capitalize() for word in s.split('_'))

def generate_getter_setter(ftype, fname):
    """生成getter和setter方法"""
    # 首字母大写
    cap_name = fname[0].upper() + fname[1:] if fname else ''
    # 判断布尔类型的getter
    is_bool = ftype.lower() in ('boolean', 'java.lang.boolean', 'boolean', 'java.lang.Boolean', 'Boolean')
    getter_prefix = "is" if is_bool and cap_name.startswith("Is") == False else "get"
    getter_name = getter_prefix + cap_name

    code = []
    if is_bool:
        code.append(f"    public {ftype} {getter_name}() {{")
    else:
        code.append(f"    public {ftype} {getter_name}() {{")
    code.append(f"        return this.{fname};")
    code.append(f"    }}")
    code.append("")
    code.append(f"    public void set{cap_name}({ftype} {fname}) {{")
    code.append(f"        this.{fname} = {fname};")
    code.append(f"    }}")
    code.append("")
    return "\n".join(code)

for root, dirs, files in os.walk(entity_dir):
    for filename in files:
        if not filename.endswith('.java'):
            continue

        filepath = os.path.join(root, filename)
        with open(filepath, 'r', encoding='utf-8') as f:
            content = f.read()

        # 检查是否已有显式getter
        if re.search(r'public\s+\w+\s+get\w+\s*\(', content):
            print(f"[SKIP] 已有getter: {filename}")
            continue

        # 移除@Data注解（如果存在）
        content = re.sub(r'@Data\s*\n', '', content)

        # 提取所有private字段
        # 匹配格式：private <type> <name>;
        field_pattern = r'private\s+([\w<>\[\],\s]+)\s+(\w+)\s*[;=]'
        fields = []
        for m in re.finditer(field_pattern, content):
            ftype = m.group(1).strip()
            fname = m.group(2).strip()
            # 排除静态常量
            if 'static' in content[m.start():m.start()+200]:
                continue
            fields.append((ftype, fname))

        if not fields:
            print(f"[WARN] 无字段: {filename}")
            continue

        # 在类结束前添加getter/setter
        # 找最后一个 '}' 的位置（排除注释中的）
        lines = content.split('\n')
        # 从后往前找非注释的行
        insert_idx = -1
        brace_count = 0
        for i in range(len(lines)-1, -1, -1):
            line = lines[i].strip()
            if line == '}':
                brace_count += 1
            elif line.startswith('*/'):
                continue
            elif line.startswith('*'):
                continue
            elif line.startswith('//'):
                continue
            elif '{' in line and '}' not in line:
                brace_count -= 1
                if brace_count == 0:
                    insert_idx = i
                    break

        if insert_idx == -1:
            print(f"[ERR] 无法定位插入位置: {filename}")
            continue

        # 生成getter/setter代码
        methods = []
        for ftype, fname in fields:
            methods.append(generate_getter_setter(ftype, fname))

        methods_code = "\n".join(methods)

        # 插入到类结束前
        lines.insert(insert_idx, methods_code)
        new_content = '\n'.join(lines)

        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(new_content)

        print(f"[OK] {filename}: {len(fields)}个字段, 添加了{len(methods)}个方法")

print("\n所有Entity类处理完成！")
