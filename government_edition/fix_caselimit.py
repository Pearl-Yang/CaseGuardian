"""
修复CaseTimeLimit.java的getter/setter命名问题
"""
import re

filepath = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity\CaseTimeLimit.java"

with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# 删除错误的getter方法
wrong_getters = [
    'getIsdefenseoverdue',
    'getIsevidenceoverdue',
    'getIshearingnoticeoverdue',
    'getIsjudgmentdeliveryoverdue',
    'getIsarchiveoverdue',
]

for getter in wrong_getters:
    # 匹配整个方法
    pattern = rf'    public Boolean {getter}\(\) \{{\s*return this\.\w+;\s*\}}\n\n'
    content = re.sub(pattern, '', content)
    print(f"Removed: {getter}")

# 补充缺失的setter方法
# 在calculateComplianceScore方法之前插入正确的setter
missing_setters = [
    ('isDefenseOverdue', 'Boolean isDefenseOverdue'),
    ('isEvidenceOverdue', 'Boolean isEvidenceOverdue'),
    ('isHearingNoticeOverdue', 'Boolean isHearingNoticeOverdue'),
    ('isJudgmentDeliveryOverdue', 'Boolean isJudgmentDeliveryOverdue'),
    ('isArchiveOverdue', 'Boolean isArchiveOverdue'),
]

setters_code = ''
for name, sig in missing_setters:
    setters_code += f'    public void setIs{name[2:].capitalize() if name.startswith("is") else name.capitalize()}({sig}) {{\n        this.{name} = {name};\n    }}\n\n'

# 在calculateComplianceScore方法前插入setter
content = content.replace(
    '    public void calculateComplianceScore() {',
    setters_code + '    public void calculateComplianceScore() {'
)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)

print("Fixed CaseTimeLimit.java")
