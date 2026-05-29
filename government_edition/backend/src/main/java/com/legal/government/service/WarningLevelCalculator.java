package com.legal.government.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * 预警级别计算服务
 * 根据案件阶段的时间节点和法定期限计算预警级别
 */
@Service
public class WarningLevelCalculator {

    // 预警级别常量
    public static final String WARNING_GREEN = "GREEN";    // 正常
    public static final String WARNING_YELLOW = "YELLOW";  // 关注
    public static final String WARNING_ORANGE = "ORANGE";  // 警告
    public static final String WARNING_RED = "RED";        // 危急

    // 默认预警阈值（百分比）
    private static final double DEFAULT_GREEN_THRESHOLD = 50.0;   // >50% 绿色
    private static final double DEFAULT_YELLOW_THRESHOLD = 20.0;  // 20-50% 黄色
    private static final double DEFAULT_ORANGE_THRESHOLD = 5.0;   // 5-20% 橙色
    // <5% 红色

    // ==================== 基础计算方法 ====================

    /**
     * 根据剩余天数计算预警级别
     *
     * @param deadline       截止日期
     * @param today          当前日期（可选，默认今天）
     * @param deadlineDays    法定期限总天数（用于计算百分比）
     * @return 预警级别
     */
    public String calculateWarningLevelByDays(LocalDate deadline, LocalDate today, int deadlineDays) {
        if (deadline == null) {
            return WARNING_GREEN;
        }

        long remainingDays = ChronoUnit.DAYS.between(today, deadline);

        // 已超期
        if (remainingDays < 0) {
            return WARNING_RED;
        }

        // 计算剩余百分比
        double remainingPercent = (double) remainingDays / deadlineDays * 100;

        return calculateWarningLevelByPercent(remainingPercent);
    }

    /**
     * 根据百分比计算预警级别
     *
     * @param remainingPercent 剩余百分比（0-100）
     * @return 预警级别
     */
    public String calculateWarningLevelByPercent(double remainingPercent) {
        if (remainingPercent < DEFAULT_ORANGE_THRESHOLD) {
            return WARNING_RED;
        } else if (remainingPercent < DEFAULT_YELLOW_THRESHOLD) {
            return WARNING_ORANGE;
        } else if (remainingPercent < DEFAULT_GREEN_THRESHOLD) {
            return WARNING_YELLOW;
        } else {
            return WARNING_GREEN;
        }
    }

    /**
     * 根据开始日期和截止日期计算预警级别
     *
     * @param startDate 开始日期
     * @param deadline  截止日期
     * @param today     当前日期（可选，默认今天）
     * @return 预警级别
     */
    public String calculateWarningLevel(LocalDate startDate, LocalDate deadline, LocalDate today) {
        if (startDate == null || deadline == null) {
            return WARNING_GREEN;
        }

        LocalDate todayDate = today != null ? today : LocalDate.now();

        long totalDays = ChronoUnit.DAYS.between(startDate, deadline);
        long elapsedDays = ChronoUnit.DAYS.between(startDate, todayDate);
        long remainingDays = ChronoUnit.DAYS.between(todayDate, deadline);

        // 已超期
        if (remainingDays < 0) {
            return WARNING_RED;
        }

        // 计算进度百分比
        if (totalDays <= 0) {
            return WARNING_GREEN;
        }

        double elapsedPercent = (double) elapsedDays / totalDays * 100;
        double remainingPercent = 100 - elapsedPercent;

        return calculateWarningLevelByPercent(remainingPercent);
    }

    /**
     * 计算进度百分比
     *
     * @param startDate 开始日期
     * @param deadline  截止日期
     * @param today     当前日期（可选，默认今天）
     * @return 进度百分比（0-100）
     */
    public int calculateProgress(LocalDate startDate, LocalDate deadline, LocalDate today) {
        if (startDate == null || deadline == null) {
            return 0;
        }

        LocalDate todayDate = today != null ? today : LocalDate.now();

        long totalDays = ChronoUnit.DAYS.between(startDate, deadline);
        long elapsedDays = ChronoUnit.DAYS.between(startDate, todayDate);

        if (totalDays <= 0) {
            return 100;
        }

        int progress = (int) ((double) elapsedDays / totalDays * 100);
        return Math.min(100, Math.max(0, progress));
    }

    /**
     * 计算剩余天数
     */
    public long calculateRemainingDays(LocalDate deadline, LocalDate today) {
        if (deadline == null) {
            return Integer.MAX_VALUE;
        }
        LocalDate todayDate = today != null ? today : LocalDate.now();
        return ChronoUnit.DAYS.between(todayDate, deadline);
    }

    // ==================== 公安侦查阶段预警 ====================

    /**
     * 计算侦查羁押期限预警
     * 拘留最长37天，逮捕后羁押期限根据案件复杂程度
     */
    public String calculatePoliceCustodyWarning(LocalDate custodyStartDate, LocalDate custodyDeadline, LocalDate today) {
        return calculateWarningLevel(custodyStartDate, custodyDeadline, today);
    }

    /**
     * 计算补充侦查期限预警
     * 补充侦查期限为1个月，可以延长
     */
    public String calculateSupplementaryInvestigationWarning(LocalDate startDate, LocalDate deadline, LocalDate today) {
        if (startDate == null || deadline == null) {
            return WARNING_GREEN;
        }

        LocalDate todayDate = today != null ? today : LocalDate.now();
        long remainingDays = ChronoUnit.DAYS.between(todayDate, deadline);

        // 7天内橙色预警
        if (remainingDays <= 7) {
            return remainingDays <= 0 ? WARNING_RED : WARNING_ORANGE;
        }

        // 14天内黄色预警
        if (remainingDays <= 14) {
            return WARNING_YELLOW;
        }

        return WARNING_GREEN;
    }

    // ==================== 检察院审查阶段预警 ====================

    /**
     * 计算批准逮捕期限预警
     * 公安机关提请批准逮捕后，检察院应在7日内决定
     */
    public String calculateArrestApprovalWarning(LocalDate requestDate, LocalDate deadline, LocalDate today) {
        if (requestDate == null || deadline == null) {
            return WARNING_GREEN;
        }

        LocalDate todayDate = today != null ? today : LocalDate.now();
        long remainingDays = ChronoUnit.DAYS.between(todayDate, deadline);

        // 2天内橙色预警
        if (remainingDays <= 2) {
            return remainingDays <= 0 ? WARNING_RED : WARNING_ORANGE;
        }

        // 4天内黄色预警
        if (remainingDays <= 4) {
            return WARNING_YELLOW;
        }

        return WARNING_GREEN;
    }

    /**
     * 计算审查起诉期限预警
     * 审查起诉期限为1-1.5个月
     */
    public String calculateProsecutionWarning(LocalDate startDate, LocalDate deadline, LocalDate today) {
        return calculateWarningLevel(startDate, deadline, today);
    }

    // ==================== 法院审判阶段预警 ====================

    /**
     * 计算审理期限预警
     * 简易程序20天，普通程序3个月
     */
    public String calculateTrialWarning(LocalDate startDate, LocalDate deadline, LocalDate today) {
        if (startDate == null || deadline == null) {
            return WARNING_GREEN;
        }

        LocalDate todayDate = today != null ? today : LocalDate.now();
        long remainingDays = ChronoUnit.DAYS.between(todayDate, deadline);

        // 7天内橙色预警
        if (remainingDays <= 7) {
            return remainingDays <= 0 ? WARNING_RED : WARNING_ORANGE;
        }

        // 15天内黄色预警
        if (remainingDays <= 15) {
            return WARNING_YELLOW;
        }

        return WARNING_GREEN;
    }

    /**
     * 计算延期审理预警
     */
    public String calculateTrialPostponementWarning(LocalDate originalDeadline, LocalDate newDeadline, LocalDate today) {
        // 如果有延期，预警等级应该升级
        String originalWarning = calculateWarningLevelByDays(originalDeadline, today, 90);
        String newWarning = calculateWarningLevelByDays(newDeadline, today, 90);

        // 返回较高（更危险）的预警级别
        return getHigherWarningLevel(originalWarning, newWarning);
    }

    // ==================== 综合预警计算 ====================

    /**
     * 计算案件综合预警级别
     * 取所有阶段中最高的预警级别
     */
    public String calculateOverallWarningLevel(String... warningLevels) {
        int maxLevel = 0;
        for (String level : warningLevels) {
            if (level != null) {
                maxLevel = Math.max(maxLevel, getWarningLevelPriority(level));
            }
        }
        return getWarningLevelByPriority(maxLevel);
    }

    /**
     * 获取预警级别优先级（数值越高越紧急）
     */
    private int getWarningLevelPriority(String level) {
        return switch (level) {
            case WARNING_GREEN -> 0;
            case WARNING_YELLOW -> 1;
            case WARNING_ORANGE -> 2;
            case WARNING_RED -> 3;
            default -> 0;
        };
    }

    /**
     * 根据优先级获取预警级别
     */
    private String getWarningLevelByPriority(int priority) {
        return switch (priority) {
            case 3 -> WARNING_RED;
            case 2 -> WARNING_ORANGE;
            case 1 -> WARNING_YELLOW;
            default -> WARNING_GREEN;
        };
    }

    /**
     * 获取较高的预警级别
     */
    private String getHigherWarningLevel(String level1, String level2) {
        int priority1 = getWarningLevelPriority(level1);
        int priority2 = getWarningLevelPriority(level2);
        return priority1 >= priority2 ? level1 : level2;
    }

    // ==================== 预警信息生成 ====================

    /**
     * 生成预警原因描述
     */
    public String generateWarningReason(String stageName, LocalDate deadline, LocalDate today) {
        if (deadline == null) {
            return null;
        }

        LocalDate todayDate = today != null ? today : LocalDate.now();
        long remainingDays = ChronoUnit.DAYS.between(todayDate, deadline);

        if (remainingDays < 0) {
            return stageName + "已超期" + Math.abs(remainingDays) + "天";
        } else if (remainingDays == 0) {
            return stageName + "今日到期";
        } else if (remainingDays <= 7) {
            return stageName + "即将到期，剩余" + remainingDays + "天";
        } else {
            return null; // 正常情况下不返回预警原因
        }
    }

    /**
     * 获取预警颜色代码
     */
    public String getWarningColor(String warningLevel) {
        return switch (warningLevel) {
            case WARNING_GREEN -> "#67c23a";
            case WARNING_YELLOW -> "#e6a23c";
            case WARNING_ORANGE -> "#f56c6c";
            case WARNING_RED -> "#ff4d4f";
            default -> "#67c23a";
        };
    }

    /**
     * 获取预警级别名称
     */
    public String getWarningLevelName(String warningLevel) {
        return switch (warningLevel) {
            case WARNING_GREEN -> "正常";
            case WARNING_YELLOW -> "关注";
            case WARNING_ORANGE -> "警告";
            case WARNING_RED -> "危急";
            default -> "未知";
        };
    }
}
