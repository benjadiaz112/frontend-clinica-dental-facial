# Informe de cobertura de pruebas

Proyecto Clínica Aura, medición del backend realizada el 4 de diciembre de 2026 con Java 21, Maven, JUnit, Mockito y JaCoCo 0.8.13. La ejecución se hizo con los cambios locales de Profesionales que agregan el listado completo. Las cifras corresponden a pruebas unitarias y a la medición de código Java de cada módulo.

## Cómo se midió

Desde la carpeta `backend` se ejecutó:

```bash
mvn clean test
```

El comando ejecuta las pruebas y JaCoCo genera un informe HTML y CSV en `<módulo>/target/site/jacoco/`. Para revisarlo, abre, por ejemplo, `agenda/target/site/jacoco/index.html` en el navegador. Las carpetas `target` se generan localmente con Maven.

La cobertura de líneas indica cuántas líneas con código se ejecutaron durante las pruebas. La cobertura de ramas muestra cuántos resultados posibles de condiciones se ejecutaron. Una línea ejecutada no garantiza que todos sus resultados estén probados.

## Resultados de JaCoCo

| Módulo | Líneas ejecutadas / total | Cobertura de líneas | Ramas ejecutadas / total | Cobertura de ramas |
| --- | ---: | ---: | ---: | ---: |
| Usuarios | 12 / 69 | 17,4 % | 6 / 32 | 18,8 % |
| Tratamientos | 8 / 51 | 15,7 % | 1 / 10 | 10,0 % |
| Profesionales | 12 / 41 | 29,3 % | 2 / 4 | 50,0 % |
| Agenda | 30 / 55 | 54,5 % | 7 / 10 | 70,0 % |
| Reservas | 14 / 78 | 17,9 % | 1 / 16 | 6,3 % |
| Gateway | 0 / 3 | 0,0 % | 0 / 0 | Sin ramas medibles |

Las cifras se obtuvieron sumando las líneas y ramas cubiertas y no cubiertas de cada archivo `jacoco.csv`. Incluyen las clases propias del módulo, como controladores y clases de inicio. La cobertura del módulo compartido `comun` no se ha agregado entre servicios y no se presenta como porcentaje de todo el proyecto.

## Resultado de las pruebas

La ejecución terminó correctamente con **11 pruebas unitarias aprobadas**, sin fallos. La prueba de integración del Gateway quedó **omitida**, porque requiere habilitarla expresamente y tener funcionando la aplicación completa con MySQL y las variables de demostración. Por eso la medición de Gateway muestra 0 % en este informe.

Las pruebas unitarias usan Mockito para simular dependencias. Cubren, entre otros casos, validación de cuenta, rechazo de duplicados, filtrado y listado de profesionales, generación de horarios y cancelación de reservas. Las pruebas no ejecutan todos los controladores, las operaciones de MySQL ni todos los recorridos de la aplicación.

Para ejecutar la integración, inicia el frontend, Gateway, los microservicios y MySQL, carga las variables de prueba y ejecuta:

```bash
source ~/.clinica-aura-local.env
AURA_PRUEBA_INTEGRACION=true mvn -pl gateway test
```

Esa prueba llama a los servicios en ejecución mediante HTTP. El informe JaCoCo de este comando mide el proceso de pruebas del módulo Gateway, por lo que **no representa automáticamente la cobertura de los procesos Java externos**.

El frontend conserva cinco pruebas QUnit de validaciones. Se ejecutan con `npm test` desde `frontend`, pero esta medición no incluye cobertura JavaScript. No se ha calculado un porcentaje conjunto del frontend y backend.
