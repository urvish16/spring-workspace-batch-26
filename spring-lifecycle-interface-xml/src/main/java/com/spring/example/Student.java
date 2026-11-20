package com.spring.example;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;

public class Student implements InitializingBean, DisposableBean {

    public Student() {
        System.out.println("1, Constructor called");
    }


    @Override
    public void destroy() throws Exception {
        System.out.println("4, destroy() called");
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        System.out.println("2, afterPropertiesSet() called");
    }

    public void display(){
        System.out.println("3, Bean is ready to use");
    }
}
