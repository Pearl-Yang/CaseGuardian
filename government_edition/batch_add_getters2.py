"""
批量修复 Entity 类：移除@Data，添加完整 getter/setter
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

# 收集所有java文件
java_files = []
for root, dirs, files in os.walk(entity_dir):
    for f in files:
        if f.endswith('.java'):
            java_files.append(os.path.join(root, f))

print(f"找到 {len(java_files)} 个 Java 文件")

def get_java_type(raw_type):
    """清理Java类型字符串"""
    t = raw_type.strip()
    # 移除泛型周围的空格
    t = re.sub(r'<\s*', '<', t)
    t = re.sub(r'\s*>', '>', t)
    return t

def get_camel_name(fname):
    """将下划线转为驼峰"""
    return ''.join(part.capitalize() for part in fname.split('_'))

def generate_getter(ftype, fname):
    """生成getter方法"""
    cap = get_camel_name(fname)
    # 布尔类型用 is 开头
    is_bool = ftype.lower() in ('boolean', 'java.lang.boolean', 'java.lang.Boolean', 'Boolean')
    prefix = "is" if is_bool and not fname.startswith('is') else "get"
    return f"    public {ftype} {prefix}{cap}() {{\n        return this.{fname};\n    }}\n"

def generate_setter(ftype, fname):
    """生成setter方法"""
    cap = get_camel_name(fname)
    return f"    public void set{cap}({ftype} {fname}) {{\n        this.{fname} = {fname};\n    }}\n"

for filepath in java_files:
    filename = os.path.basename(filepath)
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 跳过没有@Data的类（可能已处理）
    if '@Data' not in content:
        # 检查是否已有getter
        if re.search(r'public\s+\w+\s+get\w+\s*\(', content):
            continue
        print(f"[SKIP] 无@Data且无getter: {filename}")
        continue

    # 移除@Data
    content = re.sub(r'@Data\s*\n', '', content)

    # 提取所有 private 字段
    # 匹配: private <type> <name>;
    field_pattern = r'private\s+([\w<>,\[\]\s]+)\s+(\w+)\s*[;=]'
    fields = []
    for m in re.finditer(field_pattern, content):
        ftype = get_java_type(m.group(1))
        fname = m.group(2).strip()
        # 跳过静态常量
        start = m.start()
        context = content[max(0,start-50):start+50]
        if 'static final' in context or 'final static' in context:
            continue
        fields.append((ftype, fname))

    if not fields:
        print(f"[WARN] 未提取到字段: {filename}")
        continue

    # 在类结束前插入方法
    # 找最后一个 '}' 的位置
    last_brace = content.rfind('\n}')
    if last_brace == -1:
        print(f"[ERR] 找不到类结束: {filename}")
        continue

    # 生成方法代码
    methods = []
    for ftype, fname in fields:
        methods.append(generate_getter(ftype, fname))
        methods.append(generate_setter(ftype, fname))
    methods_code = "\n".join(methods)

    # 插入
    new_content = content[:last_brace] + "\n" + methods_code + "\n}\n"

    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(new_content)

    print(f"[OK] {filename}: {len(fields)} fields, {len(methods)} methods")

print("\n处理完成！")
