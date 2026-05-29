"""
清理CaseTimeNode.java中的错误getter/setter
"""
import re

filepath = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity\CaseTimeNode.java"

with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# 删除错误的 getter/setter
patterns_to_remove = [
    r'    public Boolean isIscompleted\(\) \{[^}]*\}',
    r'    public Boolean isIswarning\(\) \{[^}]*\}',
    r'    public void setIscompleted\(Boolean[^)]*\) \{[^}]*\}',
    r'    public void setIswarning\(Boolean[^)]*\) \{[^}]*\}',
]

removed = 0
for pattern in patterns_to_remove:
    matches = list(re.finditer(pattern, content))
    for m in reversed(matches):
        content = content[:m.start()] + content[m.end():]
        removed += 1

if removed > 0:
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)
    print(f"已删除 {removed} 个错误的getter/setter")
else:
    print("无需清理")
