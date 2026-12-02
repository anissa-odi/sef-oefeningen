package be.odisee.gamenighthub.app;

import be.odisee.gamenighthub.model.User;
import be.odisee.gamenighthub.repository.UserRepository;
import be.odisee.gamenighthub.repository.jdbc.MySQLUserRepository;
import be.odisee.gamenighthub.security.BcryptPasswordHasher;
import be.odisee.gamenighthub.service.AanmeldService;
import java.util.Scanner;

/**
 * Registreren en aanmelden tegen de echte databank, met een echte hasher.
 * Het wachtwoord wordt ingetypt in de console: zo staat het nergens in de code.
 * Starten: rechtsklik → Run 'AanmeldDemo.main()' (met DB_PASSWORD in de run-configuratie).
 */
public class AanmeldDemo {
    public static void main(String[] args) {
        UserRepository userRepository = new MySQLUserRepository();
        AanmeldService aanmeldService = new AanmeldService(userRepository, new BcryptPasswordHasher());
        Scanner in = new Scanner(System.in);

        System.out.print("E-mailadres: ");
        String email = in.nextLine().trim();

        if (!userRepository.bestaatEmail(email)) {
            System.out.print("Nieuw account. Naam: ");
            String naam = in.nextLine().trim();
            System.out.print("Kies een wachtwoord (min. 8 tekens): ");
            String wachtwoord = in.nextLine();
            long start = System.nanoTime();
            aanmeldService.registreer(naam, email, wachtwoord);
            System.out.printf("Geregistreerd. Hashen duurde %d ms.%n", (System.nanoTime() - start) / 1_000_000);
        }

        System.out.print("Wachtwoord om aan te melden: ");
        String poging = in.nextLine();
        User user = aanmeldService.meldAan(email, poging);
        System.out.println(user == null
                ? "Aanmelden mislukt: onbekend e-mailadres of fout wachtwoord."
                : "Welkom, " + user.getNaam() + "!");
    }
}
