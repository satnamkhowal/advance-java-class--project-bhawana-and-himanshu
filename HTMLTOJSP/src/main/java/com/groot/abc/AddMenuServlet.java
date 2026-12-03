package com.groot.abc;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Types;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.groot.abc.DBConnection;

/**
 * Servlet implementation class AddMenuServlet
 */
@WebServlet("/admn/src/add-menu-servlet")
public class AddMenuServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public AddMenuServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
	}
	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		request.setCharacterEncoding("UTF-8");

        String name = request.getParameter("name");
        String text = request.getParameter("text");
        String url = request.getParameter("url");
        String parentValue = request.getParameter("parent_id");
        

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

            response.sendRedirect("./add-menu.jsp");

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid parent menu ID.");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
