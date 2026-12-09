# Reglas de negocio

## Modelo
Una franquicia se compone de sucursales y una sucursal se compone de productos.

![Diagrama de clases](diagrama-clases.png)

## Reglas
| Código | Regla |
|---|---|
| RN-01 | El nombre de la franquicia, la sucursal y el producto es obligatorio, no puede estar vacío ni tener espacios a los lados, y tiene máximo 50 caracteres. |
| RN-02 | Una sucursal pertenece a exactamente una franquicia y un producto a exactamente una sucursal. |
| RN-03 | El stock es obligatorio, entero y mayor o igual a 0. |
| RN-04 | No puede haber dos franquicias con el mismo nombre (sin distinguir mayúsculas). |
| RN-05 | Dentro de una franquicia no se repiten nombres de sucursal, y dentro de una sucursal no se repiten nombres de producto (sin distinguir mayúsculas). |
| RN-06 | Las actualizaciones de nombre cumplen RN-01, RN-04 y RN-05. |
| RN-07 | Operar sobre una franquicia, sucursal o producto inexistente genera un error de recurso no encontrado. |
| RN-08 | La consulta de mayor stock devuelve un producto por sucursal. Las sucursales sin productos se omiten y en caso de empate se devuelve uno. |