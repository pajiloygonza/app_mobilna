DROP INDEX ux_students_active_email;

CREATE UNIQUE INDEX ux_students_email ON students (LOWER(email));
