
package com.restaurant;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


public class EditMenuServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        try {
            int id = Integer.parseInt(request.getParameter("id"));

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    throw new ServletException("Database connection failed.");
                }

                String sql = "SELECT * FROM menu WHERE id=?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, id);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            response.sendError(404, "Menu not found");
                            return;
                        }

                        String name = rs.getString("name");
                        String text = rs.getString("text");
                        String url = rs.getString("url");
                        int isParent = rs.getInt("isParent");

                        Object parentValue = rs.getObject("parent_id");

                        int parentId = parentValue == null
                                ? 0 : ((Number) parentValue).intValue();

                        PrintWriter out = response.getWriter();

                        MenuUtil.header(out, "Edit Menu");

                        out.println("<form method='post' action='EditMenuServlet'>");

                        out.println("<input type='hidden' name='id' value='" + id + "'>");

                        out.println("<div class='mb-3'>");
                        out.println("<label class='form-label'>Menu Name</label>");
                        out.println("<input type='text' name='name' class='form-control' value='"
                                + MenuUtil.escape(name) + "' required>");
                        out.println("</div>");

                        out.println("<div class='mb-3'>");
                        out.println("<label class='form-label'>Menu Description</label>");
                        out.println("<textarea name='text' class='form-control'>"
                                + MenuUtil.escape(text) + "</textarea>");
                        out.println("</div>");

                        out.println("<div class='mb-3'>");
                        out.println("<label class='form-label'>Menu URL</label>");
                        out.println("<input type='text' name='url' class='form-control' value='"
                                + MenuUtil.escape(url) + "' required>");
                        out.println("</div>");

                        out.println("<div class='mb-3'>");
                        out.println("<label class='form-label'>Parent Menu</label>");
                        out.println("<select name='parent_id' class='form-select'>");

                        MenuUtil.parentOptions(out, con, parentId, id);

                        out.println("</select></div>");

                        out.println("<div class='form-check mb-3'>");

                        out.println("<input type='checkbox' name='hasChildren' value='1' "
                                + "class='form-check-input' id='parentCheck' "
                                + (isParent == 1 ? "checked" : "") + ">");

                        out.println("<label class='form-check-label' for='parentCheck'>"
                                + "This menu will contain child menus</label>");

                        out.println("</div>");

                        out.println("<button type='submit' class='btn btn-success'>Update Menu</button>");

                        out.println("</form>");

                        MenuUtil.footer(out);
                    }
                }
            }

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid menu ID");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {
            int id = Integer.parseInt(request.getParameter("id"));

            String name = request.getParameter("name");
            String text = request.getParameter("text");
            String url = request.getParameter("url");
            String parentValue = request.getParameter("parent_id");
            String hasChildren = request.getParameter("hasChildren");

            if (name == null || name.trim().isEmpty()
                    || url == null || url.trim().isEmpty()) {
                response.sendError(400, "Name and URL are required");
                return;
            }

            Integer parentId = null;
            int isParent = 0;

            if (parentValue != null && !parentValue.trim().isEmpty()) {
                parentId = Integer.parseInt(parentValue);
            }

            if (parentId != null && parentId == id) {
                response.sendError(400, "Menu cannot be its own parent");
                return;
            }

            if (parentId == null && "1".equals(hasChildren)) {
                isParent = 1;
            }

            String sql = "UPDATE menu SET name=?, `text`=?, url=?, "
                       + "isParent=?, parent_id=? WHERE id=?";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    throw new ServletException("Database connection failed.");
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, name.trim());
                    ps.setString(2, text);
                    ps.setString(3, url.trim());
                    ps.setInt(4, isParent);

                    if (parentId == null) {
                        ps.setNull(5, Types.INTEGER);
                    } else {
                        ps.setInt(5, parentId);
                    }

                    ps.setInt(6, id);

                    int result = ps.executeUpdate();

                    if (result == 0) {
                        response.sendError(404, "Menu not found");
                        return;
                    }
                }
            }

            response.sendRedirect(
                    request.getContextPath() + "/ViewMenuServlet");

        } catch (NumberFormatException e) {
            response.sendError(400, "Invalid menu ID");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
