package com.inventario.stock.read;

import java.sql.*;
import java.util.*;

public class DaoStock {

  public Map<String,Object> findByProductoBodega(long p,long b) throws Exception {
    try (var con = OracleWallet.getConnection();
         var ps = con.prepareStatement("SELECT ID,PRODUCTO_ID,BODEGA_ID,STOCK FROM STOCK_BODEGA WHERE PRODUCTO_ID=? AND BODEGA_ID=?")) {
      ps.setLong(1,p); ps.setLong(2,b);
      try (var rs = ps.executeQuery()) { return rs.next()? map(rs):null; }
    }
  }

  public List<Map<String,Object>> listByProducto(long productoId) throws Exception {
    String sql = """
      SELECT s.ID,s.PRODUCTO_ID,s.BODEGA_ID,s.STOCK,b.NOMBRE AS B_NOMBRE,b.DIRECCION AS B_DIR
      FROM STOCK_BODEGA s
      JOIN BODEGA b ON s.BODEGA_ID=b.ID
      WHERE s.PRODUCTO_ID=?""";
    try (var con = OracleWallet.getConnection(); var ps = con.prepareStatement(sql)) {
      ps.setLong(1,productoId);
      try (var rs = ps.executeQuery()) {
        var out = new ArrayList<Map<String,Object>>();
        while (rs.next()) {
          out.add(Map.of(
            "id", rs.getLong("ID"),
            "productoId", rs.getLong("PRODUCTO_ID"),
            "bodegaId", rs.getLong("BODEGA_ID"),
            "stock", rs.getInt("STOCK"),
            "bodega", Map.of("id", rs.getLong("BODEGA_ID"),
                             "nombre", rs.getString("B_NOMBRE"),
                             "direccion", rs.getString("B_DIR"))
          ));
        }
        return out;
      }
    }
  }

  public List<Map<String,Object>> listByBodega(long bodegaId) throws Exception {
    String sql = """
      SELECT s.ID,s.PRODUCTO_ID,s.BODEGA_ID,s.STOCK,p.NOMBRE AS P_NOMBRE,p.SKU AS P_SKU
      FROM STOCK_BODEGA s
      JOIN PRODUCTO p ON s.PRODUCTO_ID=p.ID
      WHERE s.BODEGA_ID=?""";
    try (var con = OracleWallet.getConnection(); var ps = con.prepareStatement(sql)) {
      ps.setLong(1,bodegaId);
      try (var rs = ps.executeQuery()) {
        var out = new ArrayList<Map<String,Object>>();
        while (rs.next()) {
          out.add(Map.of(
            "id", rs.getLong("ID"),
            "productoId", rs.getLong("PRODUCTO_ID"),
            "bodegaId", rs.getLong("BODEGA_ID"),
            "stock", rs.getInt("STOCK"),
            "producto", Map.of("id", rs.getLong("PRODUCTO_ID"),
                               "nombre", rs.getString("P_NOMBRE"),
                               "sku", rs.getString("P_SKU"))
          ));
        }
        return out;
      }
    }
  }

  public int totalProducto(long productoId) throws Exception {
    try (var con = OracleWallet.getConnection();
         var ps = con.prepareStatement("SELECT COALESCE(SUM(STOCK),0) TOTAL FROM STOCK_BODEGA WHERE PRODUCTO_ID=?")) {
      ps.setLong(1,productoId);
      try (var rs = ps.executeQuery()) { return rs.next()? rs.getInt("TOTAL"):0; }
    }
  }

  private Map<String,Object> map(ResultSet rs) throws Exception {
    return Map.of("id", rs.getLong("ID"),
                  "productoId", rs.getLong("PRODUCTO_ID"),
                  "bodegaId", rs.getLong("BODEGA_ID"),
                  "stock", rs.getInt("STOCK"));
  }
}
