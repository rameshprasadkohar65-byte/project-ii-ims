package com.inventory.servlet;

import com.inventory.dao.ProductDAO;
import com.inventory.model.Product;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * ProductServlet - Handles product CRUD operations
 * URL pattern: /products?action=list|add|edit|delete|search
 */
@WebServlet("/products")
public class ProductServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!isLoggedIn(req, resp)) return;

        String action = req.getParameter("action");
        if (action == null) action = "list";

        try {
            switch (action) {
                case "add":
                    req.getRequestDispatcher("/WEB-INF/views/product_form.jsp").forward(req, resp);
                    break;

                case "edit":
                    int editId = Integer.parseInt(req.getParameter("id"));
                    req.setAttribute("product", productDAO.getProductById(editId));
                    req.getRequestDispatcher("/WEB-INF/views/product_form.jsp").forward(req, resp);
                    break;

                case "delete":
                    int delId = Integer.parseInt(req.getParameter("id"));
                    productDAO.deleteProduct(delId);
                    resp.sendRedirect(req.getContextPath() + "/products?msg=deleted");
                    break;

                case "search":
                    String keyword = req.getParameter("q");
                    req.setAttribute("products", productDAO.searchProducts(keyword));
                    req.setAttribute("keyword", keyword);
                    req.getRequestDispatcher("/WEB-INF/views/product_list.jsp").forward(req, resp);
                    break;

                case "lowstock":
                    req.setAttribute("products", productDAO.getLowStockProducts());
                    req.setAttribute("title", "Low Stock Products");
                    req.getRequestDispatcher("/WEB-INF/views/product_list.jsp").forward(req, resp);
                    break;

                default: // list
                    List<Product> products = productDAO.getAllProducts();
                    req.setAttribute("products", products);
                    req.getRequestDispatcher("/WEB-INF/views/product_list.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!isLoggedIn(req, resp)) return;

        String action = req.getParameter("action");

        try {
            Product p = new Product();
            if (req.getParameter("productId") != null && !req.getParameter("productId").isEmpty()) {
                p.setProductId(Integer.parseInt(req.getParameter("productId")));
            }
            p.setProductCode(req.getParameter("productCode"));
            p.setProductName(req.getParameter("productName"));
            p.setCategoryId(Integer.parseInt(req.getParameter("categoryId")));
            p.setSupplierId(Integer.parseInt(req.getParameter("supplierId")));
            p.setDescription(req.getParameter("description"));
            p.setUnitPrice(new BigDecimal(req.getParameter("unitPrice")));
            p.setSellingPrice(new BigDecimal(req.getParameter("sellingPrice")));
            p.setQuantityInStock(Integer.parseInt(req.getParameter("quantityInStock")));
            p.setReorderLevel(Integer.parseInt(req.getParameter("reorderLevel")));
            p.setUnit(req.getParameter("unit"));

            if ("edit".equals(action)) {
                productDAO.updateProduct(p);
                resp.sendRedirect(req.getContextPath() + "/products?msg=updated");
            } else {
                productDAO.addProduct(p);
                resp.sendRedirect(req.getContextPath() + "/products?msg=added");
            }

        } catch (Exception e) {
            req.setAttribute("error", "Error: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/product_form.jsp").forward(req, resp);
        }
    }

    private boolean isLoggedIn(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        return true;
    }
}
