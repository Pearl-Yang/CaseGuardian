"""
批量修复 Entity 类：移除@Data，添加显式 getter/setter
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

# 需要处理的文件
java_files = []
for root, dirs, files in os.walk(entity_dir):
    for f in files:
        if f.endswith('.java'):
            java_files.append(os.path.join(root, f))

print(f"找到 {len(java_files)} 个 Java 文件")

def add_getter_setter(class_name, fields):
    """为字段生成getter/setter代码"""
    lines = []
    for field in fields:
        fname = field['name']
        ftype = field['type']
        # 首字母大写
        cap = fname[0].upper() + fname[1:] if fname else ''
        lines.append(f"    public {ftype} get{cap}() {{")
        lines.append(f"        return this.{fname};")
        lines.append(f"    }}")
        lines.append("")
        lines.append(f"    public void set{cap}({ftype} {fname}) {{")
        lines.append(f"        this.{fname} = {fname};")
        lines.append(f"    }}")
        lines.append("")
    return "\n".join(lines)

for filepath in java_files:
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 跳过已有显式getter/setter的类（简单判断：是否已有 "public ... get" 和 "public ... set"）
    if re.search(r'public\s+\w+\s+get\w+\s*\(', content) and re.search(r'public\s+void\s+set\w+\s*\(', content):
        print(f"[SKIP] 已有getter/setter: {os.path.basename(filepath)}")
        continue

    # 提取字段（简化：匹配 private 字段）
    fields = []
    for m in re.finditer(r'private\s+([\w<>\[\],\s]+)\s+(\w+)\s*[;=]', content):
        ftype = m.group(1).strip()
        fname = m.group(2).strip()
        # 排除常量
        if ftype.upper() == ftype and len(ftype) < 20:
            continue
        fields.append({'type': ftype, 'name': fname})

    if not fields:
        print(f"[WARN] 未找到字段: {os.path.basename(filepath)}")
        continue

    # 在类结束前插入getter/setter
    # 找最后一个 } 的位置
    last_brace_pos = content.rfind('\n}')
    if last_brace_pos == -1:
        print(f"[ERR] 未找到类结束: {os.path.basename(filepath)}")
        continue

    getter_setter_code = add_getter_setter(os.path.basename(filepath), fields)
    new_content = content[:last_brace_pos] + "\n" + getter_setter_code + "\n}\n"

    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(new_content)
    print(f"[OK] 已添加getter/setter: {os.path.basename(filepath)} ({len(fields)}个字段)")

print("\n完成！")
