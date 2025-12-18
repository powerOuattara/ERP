package in.bushansirgur.authify.filter;

import in.bushansirgur.authify.service.AppUserDetailsService;
import in.bushansirgur.authify.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtRequestFilter extends OncePerRequestFilter {

    private final AppUserDetailsService appUserDetailsService;
    private final JwtUtil jwtUtil;

    // Logger pour le débogage
    private static final Logger logger = LoggerFactory.getLogger(JwtRequestFilter.class);

    // Utilitaire pour matcher les patterns d'URL (ex: /product/**)
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    private static final List<String> PUBLIC_URLS = List.of(
            "/login",
            "/register",
            "/send-reset-otp",
            "/reset-password",
            "/logout",
            "/product/**",
            "/stock/**" // Changé de /stock/ à /stock/** pour être cohérent
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getServletPath();
        logger.debug("JwtRequestFilter: Requête reçue pour le chemin -> {}", path);

        // Vérification si l'URL est publique via AntPathMatcher
        boolean isPublic = PUBLIC_URLS.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));

        if (isPublic) {
            logger.debug("JwtRequestFilter: URL publique détectée ({}), passage du filtre JWT.", path);
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = null;
        String email = null;

        // 1. Vérifier l'en-tête Authorization
        final String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            logger.debug("JwtRequestFilter: JWT trouvé dans l'en-tête Authorization.");
        }

        // 2. Si non trouvé dans l'en-tête, vérifier les cookies
        if (jwt == null) {
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                logger.debug("JwtRequestFilter: Cookies présents: {}", Arrays.toString(cookies));
                for (Cookie cookie : cookies) {
                    if ("jwt".equals(cookie.getName())) {
                        jwt = cookie.getValue();
                        logger.debug("JwtRequestFilter: JWT trouvé dans le cookie 'jwt'.");
                        break;
                    }
                }
            } else {
                logger.debug("JwtRequestFilter: Aucun cookie trouvé.");
            }
        }

        // 3. Valider le token et définir le contexte de sécurité
        if (jwt != null) {
            try {
                email = jwtUtil.extractEmail(jwt);
                logger.debug("JwtRequestFilter: Email extrait du JWT: {}", email);
            } catch (Exception e) {
                logger.error("JwtRequestFilter: Erreur lors de l'extraction de l'email du JWT: {}", e.getMessage());
            }

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = this.appUserDetailsService.loadUserByUsername(email);

                boolean isValid = false;
                try {
                    isValid = jwtUtil.validateToken(jwt, userDetails);
                } catch (Exception e) {
                    logger.error("JwtRequestFilter: Erreur de validation du token: {}", e.getMessage());
                }

                if (isValid) {
                    UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                    logger.debug("JwtRequestFilter: Authentification réussie pour {}", email);
                } else {
                    logger.warn("JwtRequestFilter: Token invalide pour {}", email);
                }
            }
        } else {
            logger.debug("JwtRequestFilter: Aucun JWT trouvé (Header ou Cookie).");
        }

        filterChain.doFilter(request, response);
    }
}
