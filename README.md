# Ecommerce Spring + Angular

[![Angular](https://img.shields.io/badge/Angular-DD0031?style=for-the-badge&logo=angular&logoColor=white)](https://angular.io/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F?style=for-the-badge&logo=spring&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-336791?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)

---

## Descripción

E-commerce Fullstack desarrollado con **Spring Boot** en el backend y **Angular** en el frontend. Este proyecto permite la gestión de productos, usuarios, pedidos y pagos, integrando una base de datos **PostgreSQL** y preparado para despliegue con **Docker**.

---

## Tecnologías

- **Frontend:** Angular, HTML5, CSS3, Bootstrap 5  
- **Backend:** Spring Boot, Java 17  
- **Base de datos:** PostgreSQL  
- **Contenedores:** Docker  
- **Control de versiones:** Git y GitHub  

---

## Funcionalidades

- Gestión de productos (CRUD)  
- Registro, inicio de sesión y roles  
- Carrito de compras y pedidos  
- Pagos con PayPal (sandbox en desarrollo)  
- Historial de ventas, contabilidad y ganancia por producto (administrador)  
- Control de existencias  
- API RESTful para consumo por el frontend  

---

## Instalación

Requisitos: Java 17, Node 20 o superior y Docker.

### Backend

```bash
git clone https://github.com/DaniloRiver/Ecommerce-Spring-Angular.git
cd Ecommerce-Spring-Angular/backend
cp application-local.properties.example application-local.properties   # completar los valores
docker compose up -d postgres
./mvnw spring-boot:run     # http://localhost:8085
```

Si el puerto 5432 está ocupado: `DB_PORT=5433 docker compose up -d postgres` y `DB_URL=jdbc:postgresql://localhost:5433/ecommercedb ./mvnw spring-boot:run`.

Si el volumen de PostgreSQL ya existía y no tiene la base: `docker compose exec postgres createdb -U danilo ecommercedb`.

- Bases creadas con una versión anterior: ejecutar `sql/agregar_estado_pending.sql`.
- Primer administrador: registrarse en la tienda y ejecutar `sql/asignar_admin.sql` con su email.
- Datos de ejemplo (opcional): ejecutar `sql/datos_de_prueba.sql` después de tener un administrador.
- Para probar ventas, inventario y contabilidad: ejecutar después `sql/datos_de_prueba_contabilidad.sql`.

Por ejemplo: `docker compose exec -T postgres psql -U danilo -d ecommercedb < sql/asignar_admin.sql`

### Frontend

```bash
cd Ecommerce-Spring-Angular/frontend
npm install
npm start                  # http://localhost:4200
```
