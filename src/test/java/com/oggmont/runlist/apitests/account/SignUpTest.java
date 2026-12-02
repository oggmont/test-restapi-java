package com.oggmont.runlist.apitests.account;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.USER_PROFILE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.nullValue;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Body;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.model.Login;
import com.oggmont.runlist.apitests.support.model.SignUp;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Conflict;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Account
@Feature("T-ACC-01 POST /users")
@DisplayName("T-ACC-01 POST /users (sign up)")
class SignUpTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-ACC-01-H1 sign up with every field")
    void signsUpWithEveryField() {
        SignUp body = fresh.signUpBody().withDisplayName("Sofía López").withCountry("ES");

        ApiResponse created = fresh.signUp(body).created().matches(USER_PROFILE);

        assertThat(created.location()).isEqualTo("/api/v1/users/" + body.username());
        created.then()
                .body("username", equalTo(body.username()))
                .body("display_name", equalTo("Sofía López"))
                .body("country_code", equalTo("ES"))
                .body("bio", nullValue())
                .body("avatar_url", nullValue())
                .body("is_verified", equalTo(false))
                .body("follower_count", equalTo(0))
                .body("following_count", equalTo(0));
        assertThat(created.intPath("user_id")).isPositive();
        assertThat(created.string("created_at")).isNotBlank();
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-01-H2 without a country")
    void signsUpWithoutACountry() {
        fresh.signUp(fresh.signUpBody()).created().then().body("country_code", nullValue());
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-01-H3 a lower-case country is stored upper case")
    void storesTheCountryUpperCase() {
        fresh.signUp(fresh.signUpBody().withCountry("es")).created().then().body("country_code", equalTo("ES"));
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-01-H4 the new account can log in")
    void theNewAccountCanLogIn() {
        SignUp body = fresh.signUpBody();
        fresh.signUp(body).created();

        anon().auth().login(new Login(body.username(), body.password())).ok();
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-01-I1 username with invalid characters")
    void refusesInvalidCharacters() {
        fresh.signUp(fresh.signUpBody().withUsername("Bad Name!")).invalidFields("username");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-01-I2 username too short or too long")
    void refusesUsernameLength() {
        fresh.signUp(fresh.signUpBody().withUsername("ab")).invalidFields("username");
        fresh.signUp(fresh.signUpBody().withUsername(repeat('a', 31))).invalidFields("username");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-01-I3 invalid email")
    void refusesAnInvalidEmail() {
        fresh.signUp(fresh.signUpBody().withEmail("not-an-email")).invalidFields("email");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-01-I4 unknown country")
    void refusesAnUnknownCountry() {
        fresh.signUp(fresh.signUpBody().withCountry("ZZ")).unprocessable("unknown_country");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-01-I5 password too short (D-T-01: code asserted once design and API agree)")
    void refusesAShortPassword() {
        fresh.signUp(fresh.signUpBody().withPassword("short7c")).invalidFields("password");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-01-I6 password over 72 bytes but not 72 characters")
    void refusesAPasswordOver72Bytes() {
        fresh.signUp(fresh.signUpBody().withPassword(repeat('é', 37))).unprocessable("password_too_long");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-01-I7 display_name over 80 characters")
    void refusesALongDisplayName() {
        fresh.signUp(fresh.signUpBody().withDisplayName(repeat('x', 81))).invalidFields("display_name");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-01-I8 malformed JSON")
    void refusesMalformedJson() {
        anon().account().signUp(Body.malformed()).badRequest();
    }

    @Test @Conflict @P2
    @DisplayName("T-ACC-01-C1 username taken")
    void refusesATakenUsername() {
        SignUp first = fresh.signUpBody();
        fresh.signUp(first).created();

        fresh.signUp(first.withEmail(fresh.username() + "@example.com")).conflict("username_taken");
    }

    @Test @Conflict @P2
    @DisplayName("T-ACC-01-C2 email taken")
    void refusesATakenEmail() {
        SignUp first = fresh.signUpBody();
        fresh.signUp(first).created();

        fresh.signUp(fresh.signUpBody().withEmail(first.email())).conflict("email_taken");
    }

    @Test @Empty @P2
    @DisplayName("T-ACC-01-E1 empty object")
    void refusesAnEmptyObject() {
        anon().account().signUp(Json.object()).validationFailed("username", "display_name", "email", "password");
    }

    @Test @Empty @P2
    @DisplayName("T-ACC-01-E2 blank strings")
    void refusesBlankStrings() {
        anon().account().signUp(new SignUp("", "", "", "", null)).validationFailed();
    }

    @Test @Empty @P2
    @DisplayName("T-ACC-01-E3 no body")
    void refusesNoBody() {
        anon().account().signUp(Body.none()).badRequest();
    }
}
