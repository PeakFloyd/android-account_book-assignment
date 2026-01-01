package com.example.final_assignment.bean;

/**
 * 账单记录数据模型
 * 用于存储单条账单的所有信息
 */
public class RecordBean {
    private int id;              // 数据库主键ID
    private String type;         // 类型：支出/收入
    private String category;     // 分类：餐饮/交通/购物等
    private double amount;       // 金额
    private String time;         // 时间 (格式: yyyy-MM-dd HH:mm)
    private String remark;       // 备注

    // 无参构造函数
    public RecordBean() {
    }

    // 全参构造函数
    public RecordBean(int id, String type, String category, double amount, String time, String remark) {
        this.id = id;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.time = time;
        this.remark = remark;
    }

    // 不含ID的构造函数 (插入数据库时使用)
    public RecordBean(String type, String category, double amount, String time, String remark) {
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.time = time;
        this.remark = remark;
    }

    // Getter 和 Setter 方法
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return "RecordBean{" +
                "id=" + id +
                ", type='" + type + '\'' +
                ", category='" + category + '\'' +
                ", amount=" + amount +
                ", time='" + time + '\'' +
                ", remark='" + remark + '\'' +
                '}';
    }
}