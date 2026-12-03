
package com.restaurant;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MenuUtil {

    public static String escape(String value) {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    public static void header(PrintWriter out, String title) {

        out.println("<!DOCTYPE html>");
        out.println("<html><head>");
        out.println("<title>" + escape(title) + "</title>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");

        out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css' rel='stylesheet'>");

        out.println("</head><body class='bg-light'>");
        out.println("<div class='container mt-5'>");
        out.println("<h2 class='mb-4'>" + escape(title) + "</h2>");
    }

    public static void footer(PrintWriter out) {
        out.println("</div>");
        out.println("</body></html>");
    }

    public static void parentOptions(
        PrintWriter out, Connection con,
        int selected, int excludeId) throws Exception {

        String sql = "SELECT id, name FROM menu WHERE isParent=1 AND id<>? ORDER BY name";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, excludeId);

            try (ResultSet rs = ps.executeQuery()) {

                out.println("<option value=''>No Parent (Main Menu)</option>");

                while (rs.next()) {

                    int id = rs.getInt("id");
                    String name = rs.getString("name");

                    out.println("<option value='" + id + "' "
                        + (selected == id ? "selected" : "")
                        + ">" + escape(name) + "</option>");
                }
            }
        }
    }
}
