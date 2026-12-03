
package com.restaurant;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/DeleteMenuServlet")
public class DeleteMenuServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {

            int id = Integer.parseInt(request.getParameter("id"));

            String sql = "DELETE FROM menu WHERE id=?";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    throw new ServletException("Database connection failed.");
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, id);

                    ps.executeUpdate();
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
