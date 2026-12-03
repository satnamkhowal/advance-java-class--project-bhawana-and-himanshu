
package com.restaurant;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Types;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/AddMenuServlet")
public class AddMenuServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        try (Connection con = DBConnection.getConnection()) {

            java.io.PrintWriter out = response.getWriter();

            MenuUtil.header(out, "Add New Menu");

            out.println("<form method='post' action='AddMenuServlet'>");

            out.println("<div class='mb-3'>");
            out.println("<label class='form-label'>Menu Name</label>");
            out.println("<input type='text' name='name' class='form-control' required>");
            out.println("</div>");

            out.println("<div class='mb-3'>");
            out.println("<label class='form-label'>Menu Description</label>");
            out.println("<textarea name='text' class='form-control'></textarea>");
            out.println("</div>");

            out.println("<div class='mb-3'>");
            out.println("<label class='form-label'>Menu URL</label>");
            out.println("<input type='text' name='url' class='form-control' required>");
            out.println("</div>");

            out.println("<div class='mb-3'>");
            out.println("<label class='form-label'>Parent Menu</label>");
            out.println("<select name='parent_id' class='form-select'>");

            MenuUtil.parentOptions(out, con, 0, 0);

            out.println("</select>");
            out.println("</div>");

            out.println("<div class='form-check mb-3'>");
            out.println("<input type='checkbox' name='hasChildren' value='1' class='form-check-input' id='parentCheck'>");
            out.println("<label class='form-check-label' for='parentCheck'>This menu will contain child menus</label>");
            out.println("</div>");

            out.println("<button type='submit' class='btn btn-primary'>Add Menu</button>");

            out.println("</form>");

            MenuUtil.footer(out);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String name = request.getParameter("name");
        String text = request.getParameter("text");
        String url = request.getParameter("url");
        String parentValue = request.getParameter("parent_id");
        String hasChildren = request.getParameter("hasChildren");

        if (name == null || name.trim().isEmpty()
                || url == null || url.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Menu name and URL are required.");
            return;
        }

        Integer parentId = null;
        int isParent = 0;

        try {
            if (parentValue != null && !parentValue.trim().isEmpty()) {
                parentId = Integer.parseInt(parentValue);
            }

            if (parentId == null && "1".equals(hasChildren)) {
                isParent = 1;
            }

            String sql = "INSERT INTO menu "
                    + "(name, `text`, url, isParent, parent_id) "
                    + "VALUES (?, ?, ?, ?, ?)";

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

                    ps.executeUpdate();
                }
            }

            response.sendRedirect(
                    request.getContextPath() + "/ViewMenuServlet");

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid parent menu ID.");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
