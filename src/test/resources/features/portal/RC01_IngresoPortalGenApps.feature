@RC01 @Portal @Smoke
Feature: RC01 - Ingreso al Portal GenApps

  Background:
    Given el usuario ingresa al Portal GenApps

  @RC01-CP01
  Scenario: RC01-CP01 — Ingresar al portal con usuario válido
    Then la URL contiene "apps.powerapps.com"
    And el título "Portal de flujos de negocio" es visible en el portal

  @RC01-CP02
  Scenario: RC01-CP02 — Validar visualización del menú principal
    Then el tile "GenApp Atender" es visible en el portal
    And el tile "GenApp Administrar Flujo" es visible en el portal
    And el botón Navegar del módulo "GenApp Atender" es visible

  @RC01-CP03
  Scenario: RC01-CP03 — Validar acceso a los módulos del portal
    Then el tile "GenApp Crear Flujo" es visible en el portal
    And el tile "GenApp Administrar Flujo" es visible en el portal
    And el tile "GenApp Control De Accesos" es visible en el portal
    And el tile "GenApp Funcional Informes" es visible en el portal
    And el tile "GenApp Radicar" es visible en el portal
    And el botón Navegar del módulo "GenApp Crear Flujo" es visible
    And el botón Navegar del módulo "GenApp Radicar" es visible
