"""
快速修复剩余的setter问题
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

# 需要补充的setter
fix_map = {
    'CaseStage.java': ('deleted', 'setDeleted', 'Boolean'),
    'QualityRule.java': ('isActive', 'setIsActive', 'Boolean'),  # 确保存在
    'QualityRule.java': ('isSystem', 'setIsSystem', 'Boolean'),
}

for filename, (field, setter_name, ftype) in fix_map.items():
    filepath = os.path.join(entity_dir, filename)
    if not os.path.exists(filepath):
        continue

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 检查是否已存在
    if setter_name in content:
        print(f"[OK] {filename}: {setter_name} 已存在")
        continue

    # 在getter后添加setter
    getter = f"public Boolean get{field[0].upper() + field[1:]}()" if field != 'deleted' else 'public Boolean isDeleted()'
    if getter in content:
        pos = content.find(getter)
        # 找到该getter方法的结束位置
        end_pos = content.find('}', pos)
        if end_pos != -1:
            # 在getter后插入setter
            setter_code = f'\n    public void {setter_name}({ftype} {field}) {{\n        this.{field} = {field};\n    }}\n'
            content = content[:end_pos+1] + setter_code + content[end_pos+1:]
            with open(filepath, 'w', encoding='utf-8') as f:
                f.write(content)
            print(f"[FIX] {filename}: 添加了 {setter_name}")
    else:
        print(f"[WARN] {filename}: 未找到getter {getter}")

print("完成")
