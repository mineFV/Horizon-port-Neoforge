package org.example.carried;

/** Service interface defined in a carried jar, with providers listed in its META-INF/services/. */
public interface CarriedService {
    String label(int n);
}
