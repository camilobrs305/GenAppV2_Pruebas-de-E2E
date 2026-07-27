@RC14-E2E
@E2E
Feature: Atender solicitudes en GenApp

  @RC14-E2E-OUT
  Scenario Outline: RC14-E2E — Atender una solicitud pendiente de extremo a extremo — <caso>
    Given el usuario ingresa al módulo "<modulo>"
    And accede correctamente a la pantalla Atender Solicitud
    When selecciona la pestaña "<pestana>"
    Then se muestran las solicitudes pendientes sin asignar

    When selecciona una solicitud pendiente disponible
    Then se muestra el detalle de la solicitud seleccionada
    And se visualiza la información principal de la solicitud
    And se visualiza el histórico de la solicitud
    And se visualiza la sección de archivos adjuntos

    When el usuario toma la solicitud para atenderla
    And abre la actividad pendiente de la solicitud
    And diligencia los campos con estado "<estado_atencion>"
    And adjunta los archivos obligatorios cuando aplique
    And registra las observaciones requeridas
    And envía la atención de la actividad
    Then se muestra la confirmación de envío de la actividad
    And la solicitud cambia al estado esperado
    And la solicitud se actualiza correctamente en la bandeja

    Examples:
      | caso      | modulo                   | pestana                 | estado_atencion    |
      | Atender01 | GenApp Atender Solicitud | Solicitudes sin asignar | Finalizado exitoso |
