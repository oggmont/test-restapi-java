package com.oggmont.runlist.apitests.admin;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.ROLE_CHANGE;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.model.Role;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Forbidden;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Feature("T-ADMU-01 PUT /admin/users/{username}/role")
@DisplayName("T-ADMU-01 PUT /admin/users/{username}/role")
class SetRoleTest extends AdminTest {

    @Test @Happy @P1
    @DisplayName("T-ADMU-01-H1 promote to curator: the existing token gets the role at once")
    void promotesToCurator() {
        TestUser user = fresh.user();

        as(admin()).admin().setRole(user.username(), Role.CURATOR).ok().matches(ROLE_CHANGE).then()
                .body("username", equalTo(user.username()))
                .body("role", equalTo("curator"));

        as(user).admin().createArtist(Json.object("name", "Promoted " + unique())).created();
    }

    @Test @Happy @P2
    @DisplayName("T-ADMU-01-H2 back to listener")
    void demotesToListener() {
        TestUser user = fresh.user();
        as(admin()).admin().setRole(user.username(), Role.CURATOR).ok();

        as(admin()).admin().setRole(user.username(), Role.LISTENER).ok();

        as(user).admin().createArtist(Json.object("name", "X")).forbidden();
    }

    @Test @Invalid @P2
    @DisplayName("T-ADMU-01-I1 unknown role")
    void unknownRole() {
        as(admin()).admin().setRole(fresh.user().username(), new Role("superuser")).status(422);
    }

    @Test @Invalid @P2
    @DisplayName("T-ADMU-01-I2 own role")
    void ownRole() {
        as(admin()).admin().setRole(admin().username(), Role.CURATOR).unprocessable("cannot_change_own_role");
    }

    @Test @NotFound @P2
    @DisplayName("T-ADMU-01-N1 unknown user")
    void unknownUser() {
        as(admin()).admin().setRole(data.missing(), Role.CURATOR).status(404);
    }

    @Test @Empty @P2
    @DisplayName("T-ADMU-01-E1 empty object")
    void emptyObject() {
        as(admin()).admin().setRole(fresh.user().username(), Json.object()).invalidFields("role");
    }

    @Test @Forbidden @P2
    @DisplayName("T-ADMU-01-F1 a curator or a listener")
    void curatorsAndListenersCant() {
        TestUser curator = fresh.user();
        as(admin()).admin().setRole(curator.username(), Role.CURATOR).ok();
        assertAll(
                () -> as(curator).admin().setRole(data.stranger().username(), Role.CURATOR).forbidden(),
                () -> as(data.stranger()).admin().setRole(data.stranger().username(), Role.CURATOR).forbidden());
    }

    @Test @Unauth @P2
    @DisplayName("T-ADMU-01-U1 no token")
    void needsAToken() {
        anon().admin().setRole(data.stranger().username(), Role.CURATOR).unauthorized();
    }
}
