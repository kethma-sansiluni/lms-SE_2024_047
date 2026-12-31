package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;

import java.util.List;

public class LibraryController {
    private final Library library;

    public LibraryController(Library library) {
        this.library = library;
    }

    public void addItem(String type, String id, String title, String detail) {
        String cleanId = id == null ? "" : id.trim();
        String cleanTitle = title == null ? "" : title.trim();
        String cleanDetail = detail == null ? "" : detail.trim();

        if (library.hasItem(cleanId)) {
            throw new IllegalArgumentException("An item with ID '" + cleanId + "' already exists.");
        }

        switch (type) {
            case "Book" -> library.addItem(new Book(cleanId, cleanTitle, cleanDetail));
            case "DVD" -> {
                try {
                    int minutes = Integer.parseInt(cleanDetail);
                    library.addItem(new DVD(cleanId, cleanTitle, minutes));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Duration must be a whole number");
                }
            }
            case "Magazine" -> {
                try {
                    int issue = Integer.parseInt(cleanDetail);
                    library.addItem(new Magazine(cleanId, cleanTitle, issue));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Issue number must be a whole number");
                }
            }
            default -> throw new IllegalArgumentException("Unknown item type: " + type);
        }
    }

    public void borrow(String itemId, String memberId) throws ItemNotAvailableException {
        library.borrowItem(itemId, memberId);
    }

    public void giveBack(String itemId) throws ItemNotAvailableException {
        library.returnItem(itemId);
    }

    public List<LibraryItem> getItems() {
        return library.getItems();
    }

    public List<Member> getMembers() {
        return library.getMembers();
    }

    public List<LibraryItem> search(String query) {
        return library.search(query);
    }

    public String loanReport() {
        StringBuilder report = new StringBuilder("Items currently on loan:\n");
        var loans = library.loansPerMember();
        if (loans.isEmpty()) {
            report.append("  (none)\n");
        } else {
            loans.forEach((name, count) ->
                    report.append("  ").append(name).append(": ").append(count).append("\n")
            );
        }

        var borrowedBooks = library.borrowedBookTitles();
        if (!borrowedBooks.isEmpty()) {
            report.append("\nBorrowed books:\n");
            borrowedBooks.forEach(title -> report.append("  - ").append(title).append("\n"));
        }

        report.append("\nAvailable: ").append(library.availableItems().size());
        return report.toString();
    }
}