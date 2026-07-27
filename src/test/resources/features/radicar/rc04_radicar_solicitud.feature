@RC04
@RadicarSolicitud
Feature: RC04 - Radicar Solicitud en GenApp
  Como usuario de GenApp
  Quiero radicar una solicitud a través del formulario de radicación
  Para que quede registrada con un número de caso en el sistema

  Background:
    Given el usuario ingresa al Portal GenApps
    And el usuario accede al módulo "GenApp Radicar"
    And el usuario selecciona la categoría en el módulo Radicar
    And el usuario selecciona el flujo en el módulo Radicar
    And el usuario inicia el proceso de radicación

  @RC04-E2E
  @E2E
  Scenario Outline: RC04-E2E — Radicar una solicitud de extremo a extremo en GenApp
    When el usuario diligencia todos los campos obligatorios del formulario con el usuario de atención "<usuarioAtencion>"
    And adjunta los soportes requeridos para la radicación
    And el usuario envía la solicitud
    And el usuario confirma la creación de la solicitud
    Then el popup de éxito muestra el número de caso generado con formato "PRG_YYYY_N"
    And el número de caso tiene el año actual
    And el número de caso queda almacenado para su posterior consulta

    Examples:
      | usuarioAtencion        |
      | Yanid Yuliana Tapias   |
