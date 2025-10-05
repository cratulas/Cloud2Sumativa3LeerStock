package com.inventario.stock.read;

import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.*;

import java.util.*;

public class StockReadFunction {

  private static final DaoStock dao = new DaoStock();

  @FunctionName("stock-read")
  public HttpResponseMessage run(
    @HttpTrigger(name = "req",
                 methods = {HttpMethod.GET},
                 authLevel = AuthorizationLevel.ANONYMOUS)
    HttpRequestMessage<Optional<String>> request,
    final ExecutionContext context) {

    try {
      String productoIdStr = request.getQueryParameters().get("productoId");
      String bodegaIdStr   = request.getQueryParameters().get("bodegaId");

      if (productoIdStr != null && bodegaIdStr != null) {
        long productoId = Long.parseLong(productoIdStr);
        long bodegaId = Long.parseLong(bodegaIdStr);
        Map<String,Object> result = dao.findByProductoBodega(productoId, bodegaId);
        return json(request, HttpStatus.OK, result);
      } else if (productoIdStr != null) {
        long productoId = Long.parseLong(productoIdStr);
        List<Map<String,Object>> result = dao.listByProducto(productoId);
        return json(request, HttpStatus.OK, result);
      } else if (bodegaIdStr != null) {
        long bodegaId = Long.parseLong(bodegaIdStr);
        List<Map<String,Object>> result = dao.listByBodega(bodegaId);
        return json(request, HttpStatus.OK, result);
      } else {
        return request.createResponseBuilder(HttpStatus.BAD_REQUEST)
                      .body("Debes indicar al menos 'productoId' o 'bodegaId'")
                      .build();
      }
    } catch (Exception e) {
      context.getLogger().severe("Error en lectura de stock: " + e.getMessage());
      return request.createResponseBuilder(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage())).build();
    }
  }

  private HttpResponseMessage json(HttpRequestMessage<?> req, HttpStatus status, Object body) {
    return req.createResponseBuilder(status)
              .header("Content-Type", "application/json")
              .body(body)
              .build();
  }
}
