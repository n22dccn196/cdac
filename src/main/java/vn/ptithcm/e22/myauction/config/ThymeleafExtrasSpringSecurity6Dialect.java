package vn.ptithcm.e22.myauction.config;

import org.thymeleaf.extras.springsecurity6.dialect.SpringSecurityDialect;

public class ThymeleafExtrasSpringSecurity6Dialect extends SpringSecurityDialect {

    @Override
    public String getPrefix() {
        return "sec";
    }

}