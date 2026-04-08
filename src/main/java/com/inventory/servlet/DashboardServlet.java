package com.inventory.servlet;

import com.inventory.dao.*;
import com.inventory.model.Product;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * DashboardServlet - Loads key metrics and KPIs for the dashboard
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Session guard
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            ProductDAO productDAO = new ProductDAO();
            SaleDAO    saleDAO    = new SaleDAO();
            UserDAO    userDAO    = new UserDAO();

            // KPI metrics
            req.setAttribute("totalProducts",      productDAO.getTotalProducts());
            req.setAttribute("inventoryValue",     productDAO.getTotalInventoryValue());
            req.setAttribute("totalSales",         saleDAO.getTotalSalesCount());
            req.setAttribute("totalRevenue",       saleDAO.getTotalRevenue());
            req.setAttribute("totalUsers",         userDAO.getTotalUsers());

            // Low stock alerts
            List<Product> lowStock = productDAO.getLowStockProducts();
            req.setAttribute("lowStockCount",  lowStock.size());
            req.setAttribute("lowStockItems",  lowStock);

            // Reports
            req.setAttribute("monthlySales",   saleDAO.getMonthlySalesReport());
            req.setAttribute("topProducts",    saleDAO.getTopSellingProducts(5));

            req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
