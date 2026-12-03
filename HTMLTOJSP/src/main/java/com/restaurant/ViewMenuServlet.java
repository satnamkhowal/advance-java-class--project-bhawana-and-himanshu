
package com.restaurant;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/ViewMenuServlet")
public class ViewMenuServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String sql = "SELECT m.*, p.name AS parent_name "
                   + "FROM menu m "
                   + "LEFT JOIN menu p ON m.parent_id = p.id "
                   + "ORDER BY m.id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new ServletException("Database connection failed.");
            }

            PrintWriter out = response.getWriter();

            MenuUtil.header(out, "View All Menus");

            out.println("<a href='" + request.getContextPath()
                    + "/AddMenuServlet' class='btn btn-primary mb-3'>Add New Menu</a>");

            out.println("<div class='table-responsive'>");
            out.println("<table class='table table-bordered table-striped'>");

            out.println("<thead class='table-dark'>");
            out.println("<tr>");
            out.println("<th>ID</th>");
            out.println("<th>Name</th>");
            out.println("<th>Text</th>");
            out.println("<th>URL</th>");
            out.println("<th>isParent</th>");
            out.println("<th>parent_id</th>");
            out.println("<th>Action</th>");
            out.println("</tr></thead><tbody>");

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int id = rs.getInt("id");

                    out.println("<tr>");

                    out.println("<td>" + id + "</td>");
                    out.println("<td>" + MenuUtil.escape(rs.getString("name")) + "</td>");
                    out.println("<td>" + MenuUtil.escape(rs.getString("text")) + "</td>");
                    out.println("<td>" + MenuUtil.escape(rs.getString("url")) + "</td>");
                    out.println("<td>" + rs.getInt("isParent") + "</td>");

                    Object parentId = rs.getObject("parent_id");

                    out.println("<td>"
                            + (parentId == null ? "NULL" : parentId)
                            + "</td>");

                    out.println("<td>");

                    out.println("<a href='" + request.getContextPath()
                            + "/EditMenuServlet?id=" + id
                            + "' class='btn btn-warning btn-sm me-1'>Edit</a>");

                    out.println("<form method='post' action='"
                            + request.getContextPath()
                            + "/DeleteMenuServlet' style='display:inline;'>");

                    out.println("<input type='hidden' name='id' value='" + id + "'>");

                    out.println("<button type='submit' class='btn btn-danger btn-sm' "
                            + "onclick=\"return confirm('Delete this menu? Its child menus will also be deleted.');\">Delete</button>");

                    out.println("</form>");

                    out.println("</td>");
                    out.println("</tr>");
                }
            }

            out.println("</tbody></table></div>");

            MenuUtil.footer(out);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
