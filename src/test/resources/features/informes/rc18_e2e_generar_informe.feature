@RC18 @GenerarInforme @E2E
Feature: RC18 - E2E Generar y Descargar Informe en GenApp

  Background:
    Given el usuario ingresa al Portal GenApps
    And el usuario accede al módulo "GenApp Informes"

  @RC18-E2E
  Scenario: RC18-E2E — Generar y descargar informe filtrado por flujo
    Then el módulo de Informes está cargado
    And los controles de filtro de Informes son visibles
    When el usuario el usuario selecciona el flujo en el filtro de Informes
    And el usuario establece la fecha de inicio con 6 meses atrás
    And genera el informe con el filtro aplicado
    Then los resultados del informe se muestran o el sistema indica que no hay datos
    When el usuario descarga el informe
    Then la descarga del informe procede si el botón está disponible

  @RC18-OUT @regression
  Scenario Outline: RC18-OUT — Generar informe con distintos rangos de fecha — <caso>
    Then el módulo de Informes está cargado
    And los controles de filtro de Informes son visibles
    When el usuario el usuario selecciona el flujo en el filtro de Informes
    And el usuario establece la fecha de inicio con <meses> meses atrás
    And genera el informe con el filtro aplicado
    Then los resultados del informe se muestran o el sistema indica que no hay datos

    Examples:
      | caso         | meses |
      | Un mes atrás | 1     |
      | Un trimestre | 3     |
      | Un año       | 12    |
