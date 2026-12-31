package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.LibraryItem;
import lms.model.Loanable;
import lms.model.Member;
import lms.model.Reservable;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Library {
    private final Repository<LibraryItem> items = new Repository<>(LibraryItem::getId);
    private final Repository<Member> members = new Repository<>(Member::getMemberId);

    public void addItem(LibraryItem item) {
        items.add(item);
    }

    public void addMember(Member member) {
        members.add(member);
    }

    public boolean hasItem(String id) {
        return items.exists(id);
    }

    public Member findMember(String memberId) {
        return members.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    public LibraryItem findItem(String itemId) throws ItemNotAvailableException {
        return items.findById(itemId)
                .orElseThrow(() -> new ItemNotAvailableException("No item with id '" + itemId + "'"));
    }

    public void borrowItem(String itemId, String memberId) throws ItemNotAvailableException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);
        item.loan(member);
    }

    public void returnItem(String itemId) throws ItemNotAvailableException {
        LibraryItem item = findItem(itemId);
        item.returnItem();
    }

    public void lend(Loanable thing, Member member) throws ItemNotAvailableException {
        thing.loan(member);
    }

    public void reserveIfPossible(LibraryItem item, Member member) {
        if (item instanceof Reservable r) {
            r.reserve(member);
        }
    }

    public List<LibraryItem> search(String text) {
        String query = text == null ? "" : text.trim().toLowerCase();
        if (query.isEmpty()) {
            return items.findAll();
        }
        return items.search(item -> {
            boolean matchesId = item.getId().toLowerCase().contains(query);
            boolean matchesTitle = item.getTitle().toLowerCase().contains(query);
            boolean matchesAuthor = (item instanceof Book b) && b.getAuthor().toLowerCase().contains(query);
            return matchesId || matchesTitle || matchesAuthor;
        });
    }

    public Map<String, Long> loansPerMember() {
        return items.findAll().stream()
                .filter(LibraryItem::isBorrowed)
                .collect(Collectors.groupingBy(
                        item -> item.getBorrower().getName(),
                        TreeMap::new,
                        Collectors.counting()
                ));
    }

    public List<LibraryItem> availableItems() {
        return items.findAll().stream()
                .filter(item -> !item.isBorrowed())
                .sorted(Comparator.comparing(LibraryItem::getTitle))
                .toList();
    }

    public List<String> borrowedBookTitles() {
        return items.findAll().stream()
                .filter(item -> item.isBorrowed() && item instanceof Book)
                .map(LibraryItem::getTitle)
                .sorted()
                .toList();
    }

    public List<Member> getRankedMembersByActivity() {
        return members.findAll().stream()
                .sorted()
                .toList();
    }

    public List<LibraryItem> getItems() {
        return items.findAll();
    }

    public List<Member> getMembers() {
        return members.findAll();
    }
}