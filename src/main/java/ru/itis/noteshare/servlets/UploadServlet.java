package ru.itis.noteshare.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ru.itis.noteshare.enums.Difficulity;
import ru.itis.noteshare.models.UserModel;
import ru.itis.noteshare.service.GenreService;
import ru.itis.noteshare.service.ScoreUploadService;
import ru.itis.noteshare.validation.ValidationException;

import java.io.IOException;

@WebServlet("/upload")
@MultipartConfig
public class UploadServlet extends HttpServlet {
    private ScoreUploadService scoreUploadService;
    private GenreService genreService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        scoreUploadService = (ScoreUploadService) config.getServletContext().getAttribute("scoreuploadservice");
        genreService = (GenreService) config.getServletContext().getAttribute("genreservice");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("genres", genreService.getAllGenres());
        req.setAttribute("difficulties", Difficulity.values());
        req.getRequestDispatcher("/jsp/upload.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession();
        UserModel userModel = (UserModel) session.getAttribute("user");

        String title = req.getParameter("title");
        String difficulty = req.getParameter("diff");
        String composerName = req.getParameter("composerName");

        try {
            scoreUploadService.upload(
                    userModel,
                    title,
                    difficulty,
                    composerName,
                    req.getParameterValues("genre"),
                    req.getPart("scoreFile")
            );

            resp.sendRedirect(req.getContextPath() + "/score");
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("title", title);
            req.setAttribute("composerName", composerName);
            req.setAttribute("diff", difficulty);
            req.setAttribute("genres", genreService.getAllGenres());
            req.setAttribute("difficulties", Difficulity.values());

            req.getRequestDispatcher("/jsp/upload.jsp").forward(req, resp);
        }
    }
}
