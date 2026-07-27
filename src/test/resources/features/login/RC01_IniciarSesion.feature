@RC01 @Login @Smoke
Feature: Acceso al Portal GenApps con SSO Bancolombia
  Como usuario con sesión SSO activa de Bancolombia
  Quiero poder acceder al Portal GenApps
  Para verificar que tengo acceso a la plataforma

  Background:
    Given el usuario "Automatizador" ingresa al Portal GenApps

  @smoke @RC01
  Scenario: Acceso exitoso al portal con sesión SSO activa
    Then la URL contiene "apps.powerapps.com"

  @regression @RC01
  Scenario: El portal carga las aplicaciones disponibles
    Then la URL contiene "powerapps.com"

  @regression @RC01
  Scenario Outline: RC01-OUT — El módulo "<modulo>" es visible en el portal tras el login
    Then el tile "<modulo>" es visible en el portal

    Examples:
      | modulo                    |
      | GenApp Atender            |
      | GenApp Crear Flujo        |
      | GenApp Administrar Flujo  |
