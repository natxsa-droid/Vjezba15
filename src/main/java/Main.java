package org.example;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import java.math.BigDecimal;

public class Main {
    private static SessionFactory sessionFactory;
    public static void main(String[] args) {
        try {
            sessionFactory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
        } catch (Exception e) {
            System.out.println("Greška pri učitavanju konfiguracije: " + e.getMessage());
            return;
        }

        System.out.println("--- Dodavanje novog proizvoda ---");
        addProduct("Čokolada", new BigDecimal("2.50"));
        addProduct("Kava", new BigDecimal("4.20"));

        System.out.println("\n--- Ažuriranje proizvoda s ID-jem 1 ---");
        updateProduct(1L, "Čokolada s lješnjacima", new BigDecimal("3.00"));

        System.out.println("\n--- Brisanje proizvoda s ID-jem 2 ---");
        deleteProduct(2L);

        sessionFactory.close();
    }

    public static void addProduct(String name, BigDecimal price) {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Product noviProizvod = new Product(name, price);
            session.persist(noviProizvod);
            tx.commit();
            System.out.println("Proizvod uspješno dodan!");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Greška pri dodavanju: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    public static void updateProduct(Long id, String newName, BigDecimal newPrice) {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Product proizvod = session.get(Product.class, id);
            if (proizvod != null) {
                proizvod.setName(newName);
                proizvod.setPrice(newPrice);
                session.merge(proizvod);
                System.out.println("Proizvod uspješno ažuriran!");
            } else {
                System.out.println("Proizvod s ID-jem " + id + " ne postoji.");
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Greška pri ažuriranju: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    public static void deleteProduct(Long id) {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Product proizvod = session.get(Product.class, id);
            if (proizvod != null) {
                session.remove(proizvod);
                System.out.println("Proizvod uspješno obrisan!");
            } else {
                System.out.println("Proizvod s ID-jem " + id + " ne postoji.");
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Greška pri brisanju: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
