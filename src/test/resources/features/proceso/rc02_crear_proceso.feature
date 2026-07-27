@RC02
@CrearFlujo
@E2E
Feature: Crear y configurar un flujo en GenApps
  Como usuario autorizado
  Quiero crear y configurar un flujo de trabajo
  Para dejarlo disponible para su posterior administración y radicación

  Background:
    Given el usuario ingresa al Portal GenApps
    And accede al módulo "GenApp Crear Flujo"

  Scenario Outline: Crear un flujo con parámetros, actividades y campos
    When selecciona la opción "Crear parámetros"
    And diligencia los parámetros generales del flujo
      | nombre_aplicacion  | <nombre_aplicacion>  |
      | categoria          | <categoria>          |
      | subcategoria       | <subcategoria>       |
      | tipo_ejecucion     | <tipo_ejecucion>     |
      | mensaje_bienvenida | <mensaje_bienvenida> |
      | codigo_proceso     | <codigo_proceso>     |
      | generacion_valor   | <generacion_valor>   |
    And guarda los parámetros del flujo
    And crea las actividades requeridas
      | nombre_actividad   | numero_actividad   | tipo_asignacion   | tiempo_minutos   |
      | <nombre_actividad> | <numero_actividad> | <tipo_asignacion> | <tiempo_minutos> |
     # | Atender          | 2                | Por usuario     | 60             |
    And guarda las actividades del flujo
    And crea los campos requeridos
      | nombre_campo   | tipo_campo   |  nombre_actividad  | obligatorio   | texto_extendido   | multivalor   |
      | <nombre_campo> | <tipo_campo> | <nombre_actividad> | <obligatorio> | <texto_extendido> | <multivalor> |

    And asocia los campos a las actividades correspondientes
    And guarda los campos del flujo
    Then el flujo queda creado correctamente
    And los parámetros registrados coinciden con la información ingresada
    And las actividades creadas se encuentran asociadas al flujo
    And los campos creados se encuentran asociados a las actividades correctas

    Examples:
      | nombre_aplicacion          | categoria                  | subcategoria        | tipo_ejecucion | mensaje_bienvenida                | codigo_proceso | generacion_valor | nombre_actividad  | numero_actividad | tipo_asignacion | tiempo_minutos | nombre_campo    | tipo_campo       | obligatorio | texto_extendido | multivalor |
      | Flujo Automatizado GenApps | Automatización de procesos | Pruebas funcionales | Secuencial     | Bienvenido al flujo automatizado | PRC001          | Riesgos          | Automatizacion   | 1000             |                 | 30             | AutomatizacionPruebas  | Texto            | true        | true            | false      |
