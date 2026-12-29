package com.ems.entity;

import java.io.Serializable;

/**
 * 人员抽象父类。
 * 所有属性 private 封装，对外只暴露 getter/setter。
 * Employee 继承本类，复用姓名/性别/电话属性。
 */
public abstract class Person implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;    // 姓名
    private String gender;  // 性别：M 男 / F 女
    private String phone;   // 电话

    public Person() {
    }

    public Person(String name, String gender, String phone) {
        this.name = name;
        this.gender = gender;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    /** 子类给出自己的人员描述，体现抽象类约束 */
    public abstract String describe();
}
