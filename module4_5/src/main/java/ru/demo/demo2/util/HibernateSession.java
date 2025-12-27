package ru.demo.demo2.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateSession {
    public HibernateSession(){}
    private static SessionFactory sessionFactory;
    public static SessionFactory getSessionFactory(){
        if (sessionFactory == null){
            try{
                Configuration configuration = new Configuration();
                configuration.configure("hibernate.cfg.xml");
                sessionFactory = configuration.buildSessionFactory();
            }
            catch (Exception e)
            {
                throw new RuntimeException("Ошибка инициализации Hibernate: " + e.getMessage(), e);
            }
        }
        return sessionFactory;
    }
}
