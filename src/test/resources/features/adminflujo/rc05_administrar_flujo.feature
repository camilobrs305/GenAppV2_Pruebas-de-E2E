@RC05
@AdminFlujo
Feature: RC05 - Administrar Flujo en GenApp
  Como administrador de GenApp
  Quiero configurar un flujo de extremo a extremo
  Para que quede listo con actividades, campos, usuarios y solicitud de activación


  @RC05-E2E
  @E2E
  Scenario Outline: RC05-E2E — Administrar flujo E2E parametrizado — <caso>
    Given el administrador ingresa al módulo "<modulo>"
    And selecciona una categoría y una aplicación
    And navega al flujo seleccionado
    Then accede a la pantalla de administración
    When modifica los parámetros del flujo
    Then los parámetros modificados conservan la información registrada
    When crea la actividad "<nombre_actividad>" con asignación "<asignacion>" y duración "<duracion>"
    Then la actividad creada aparece en el listado
    When crea el campo "<nombre_campo>" de tipo "<tipo_campo>" asociado a la actividad creada
    Then el campo se encuentra asociado a la actividad
    When activa la plantilla de adjunto
    Then la plantilla se encuentra habilitada
    When solicita la activación del flujo
    Then la solicitud de activación queda enviada

    Examples:
      | caso    | modulo                   | nombre_actividad | asignacion | duracion | nombre_campo | tipo_campo |
      | Flujo01 | GenApp Administrar Flujo | E2E              | Manual     | 3        | CampoE2E     | Texto      |
