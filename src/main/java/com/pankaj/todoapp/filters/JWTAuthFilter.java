package com.pankaj.todoapp.filters;

import com.pankaj.todoapp.security.CustomUserDetails;
import com.pankaj.todoapp.security.CustomUserDetailsService;
import com.pankaj.todoapp.util.JWTUtil;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JWTAuthFilter extends OncePerRequestFilter {
    private JWTUtil jwtUtil;
    private CustomUserDetailsService userDetailsService;
    @Autowired
    public JWTAuthFilter(JWTUtil jwtUtil, CustomUserDetailsService userDetailsService){
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }
    public JWTAuthFilter(){}

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
       //step 1: we will get the header
        String authHeader = request.getHeader("Authorization");//Authorization

        //step 2: we will get token from header and extract username using JwtUtil & get UserDetails
        String token = null, username=null;
        CustomUserDetails customeUserDetails = null;

        if(authHeader != null && authHeader.startsWith("Bearer ")){
            token = authHeader.substring(7);

            String tokenType = jwtUtil.getTokenType(token);
            //get tokenType null bhi de sakta hai. ager toke expire or invalid ho tab
                if (tokenType == null) {
                    // token present but couldn't parse token_type claim -> treat as invalid token
                    response.setContentType("application/json");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("{\"error\":\"Invalid token\"}");
                    return; // block immediately
                }
//            System.out.println(tokenType);
            // ager refresh token hai or refresh endpoint se request aayi to use block karni hai
            // hame adjust karne hoge allowed refresh point ko according to our app like kya endpoint hai

            String requestUri = request.getRequestURI();
//            System.out.println(requestUri);
            boolean isRefreshEndPoint = requestUri.equals("/auth/refresh-token") || requestUri.equals("/refresh-token");
            //sirf tab block karo jab refresh token ho or request endpoint refresh endpoint na ho yani other api ko access kare tab
            if("refresh".equals(tokenType) && !isRefreshEndPoint){
                response.setContentType("application/json");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"error\": \"Refresh token is not allowed for this endPoint \"}");
               response.getWriter().write("{\"status\" : \""+HttpServletResponse.SC_UNAUTHORIZED+"\" }");
                return;//ager refresh token hai or endpoint bhi refresh ka hai
            }

            if(!"refresh".equals(tokenType)){
                try {
                    username = jwtUtil.extractUsername(token);
                    if (username != null) {
                        customeUserDetails = userDetailsService.loadUserByUsername(username);
                    }
                } catch (ExpiredJwtException e) {
                    // token expired — don't set auth; let filter chain continue (will be handled by entry point)
                } catch (Exception e) {
                    // invalid token — respond or continue to let entryPoint handle
                }
            }
        }

        //ager username available hai or securityContextHolder me authentication null hai or cutomeUserDetails hai tab hi set karo
        if(username !=null && SecurityContextHolder.getContext().getAuthentication() == null && customeUserDetails != null){
            // now we need to validate user details and token
            boolean valid = jwtUtil.validate(token, customeUserDetails);
            if(valid){
                //ager valid hai to is hame securityContextHolder me set karna hoga
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(customeUserDetails, null, customeUserDetails.getAuthorities());
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));//because of this user authToken have all request details
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);

            }
        }

        filterChain.doFilter(request, response);

    }
}
