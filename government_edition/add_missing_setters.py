"""
为Entity类添加缺失的setDeleted等关键setter
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

# 需要添加 setDeleted 的类
targets = {
    'CaseTimeNode.java': 'deleted',
    'CaseStage.java': 'deleted',
    'PreEvaluationTask.java': 'deleted',
    'QualityIssue.java': 'deleted',
    'CaseSubscription.java': 'enabled',
    'LegalDocument.java': 'scanned',
    'User.java': 'departmentHead',
    'CardCorrectionFeedback.java': 'isUsedForTraining',
    'CaseCardConfig.java': 'isRequired',
    'DocumentTypeConfig.java': 'isActive',
    'ValueDictionary.java': 'isActive',
    'AssessmentIndicator.java': 'isActive',
    'AssessmentDetail.java': 'isOverdue',
}

for filename, field in targets.items():
    filepath = os.path.join(entity_dir, filename)
    if not os.path.exists(filepath):
        print(f"[SKIP] {filename}")
        continue

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 检查是否已有 setter
    setter_name = f"set{field[0].upper() + field[1:]}" if not field.startswith('is') else f"setIs{field[2:].capitalize()}"
    if setter_name in content:
        print(f"[OK] {filename}: {setter_name} 已存在")
        continue

    # 找类的结尾
    last_brace = content.rfind('\n}')
    if last_brace == -1:
        print(f"[ERR] 找不到}} : {filename}")
        continue

    # 生成 setter
    ftype = 'Boolean'  # 大多数是布尔类型
    fname = field
    if field == 'scanned':
        ftype = 'Boolean'
        setter_name = 'setIsscanned'
    elif field == 'departmentHead':
        ftype = 'Boolean'
        setter_name = 'setIsdepartmenthead'
    elif field == 'isUsedForTraining':
        ftype = 'Boolean'
        fname = 'isUsedForTraining'
        setter_name = 'setIsusedfortraining'

    setter_code = f"\n    public void {setter_name}({ftype} {fname}) {{\n        this.{fname} = {fname};\n    }}\n"
    new_content = content[:last_brace] + setter_code + '\n}\n'

    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(new_content)
    print(f"[FIX] {filename}: 添加 {setter_name}")

print("\n完成")
