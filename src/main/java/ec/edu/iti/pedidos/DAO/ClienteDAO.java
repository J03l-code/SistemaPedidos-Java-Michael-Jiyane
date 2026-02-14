/*
 * XPERTO CONTROL
 * Sistema: XpertoV1
 * Creado: 10/02/2026  21:49:01
 * 
 * Los contenidos de este archivo son propiedad privada  y estan 
 * protegidos por la licencia "XPERTO LICENCIA".
 * 
 * Copyright (C) 2026 XPERTO 
 * Todos los derechos reservados.
 */
package ec.edu.iti.pedidos.DAO;

import ec.edu.iti.pedidos.model.Cliente;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;

/**
 * Data Access Object for Cliente entity.
 * Handles database operations using JPA.
 * 
 * @author david
 * @author michael jiyane 
 */
public class ClienteDAO {

    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("PedidosPU");

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public List<Cliente> listarTodo() {
        EntityManager em = getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Cliente c", Cliente.class).getResultList();
        } catch (Exception ex) {
            System.out.println("Error al recuperar clientes: " + ex);
            return null;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void insertar(Cliente cliente) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(cliente);
            em.getTransaction().commit();
        } catch (Exception ex) {
            System.out.println("Error al insertar un cliente: " + ex);
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void actualizar(Cliente cliente) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(cliente);
            em.getTransaction().commit();
        } catch (Exception ex) {
            System.out.println("Error al actualizar un cliente: " + ex);
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void eliminar(Cliente cliente) {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            // Merge to re-attach if detached
            if (!em.contains(cliente)) {
                cliente = em.merge(cliente);
            }
            em.remove(cliente);
            em.getTransaction().commit();
        } catch (Exception ex) {
            System.out.println("Error al eliminar un cliente: " + ex);
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public List<Cliente> listarPorCedula(String cedula) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<Cliente> query = em.createQuery("SELECT c FROM Cliente c WHERE c.cliCedula LIKE :cedula",
                    Cliente.class);
            query.setParameter("cedula", "%" + cedula + "%");
            return query.getResultList();
        } catch (Exception ex) {
            System.out.println("Error al buscar cliente por cedula: " + ex);
            return null;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public List<Cliente> listarPorNombre(String nombre) {
        EntityManager em = getEntityManager();
        try {
            TypedQuery<Cliente> query = em.createQuery("SELECT c FROM Cliente c WHERE c.cliNombre LIKE :nombre",
                    Cliente.class);
            query.setParameter("nombre", "%" + nombre + "%");
            return query.getResultList();
        } catch (Exception ex) {
            System.out.println("Error al buscar cliente por nombre: " + ex);
            return null;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }
}
