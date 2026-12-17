package com.productpage.studio.config;

import com.productpage.studio.model.*;
import com.productpage.studio.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seed(UserRepository users, StorefrontRepository storefronts, MembershipRepository memberships,
                          ProductRepository products, DraftRepository drafts, PasswordEncoder encoder) {
        return args -> {
            if (users.count() > 0) return;
            User editor1 = users.save(User.builder().email("editor1@demo.com").name("Editor One").passwordHash(encoder.encode("Password@123")).build());
            User pub1 = users.save(User.builder().email("publisher1@demo.com").name("Publisher One").passwordHash(encoder.encode("Password@123")).build());
            User editor2 = users.save(User.builder().email("editor2@demo.com").name("Editor Two").passwordHash(encoder.encode("Password@123")).build());

            Storefront sf1 = storefronts.save(Storefront.builder().slug("alpha").name("Alpha Store").build());
            Storefront sf2 = storefronts.save(Storefront.builder().slug("beta").name("Beta Store").build());

            memberships.save(StorefrontMembership.builder().user(editor1).storefront(sf1).role("EDITOR").build());
            memberships.save(StorefrontMembership.builder().user(pub1).storefront(sf1).role("PUBLISHER").build());
            memberships.save(StorefrontMembership.builder().user(editor2).storefront(sf2).role("EDITOR").build());

            String sample = "[{\"type\":\"comparisonTable\",\"data\":{\"title\":\"Specs\",\"rows\":[[\"Weight\",\"1.2kg\",\"1.4kg\"]]}},{\"type\":\"imageCarousel\",\"data\":{\"images\":[\"/img/a.jpg\",\"/img/b.jpg\"]}},{\"type\":\"threeStepGuide\",\"data\":{\"steps\":[\"Unbox\",\"Configure\",\"Enjoy\"]}}]";

            Product p1 = products.save(Product.builder().storefront(sf1).slug("widget-pro").name("Widget Pro").build());
            drafts.save(Draft.builder().product(p1).contentJson(sample).schemaVersion(1).updatedBy(editor1).build());

            Product p2 = products.save(Product.builder().storefront(sf1).slug("gadget-x").name("Gadget X").build());
            drafts.save(Draft.builder().product(p2).contentJson("[]").schemaVersion(1).updatedBy(editor1).build());

            Product p3 = products.save(Product.builder().storefront(sf2).slug("beta-item").name("Beta Item").build());
            drafts.save(Draft.builder().product(p3).contentJson("[]").schemaVersion(1).updatedBy(editor2).build());
        };
    }
}
