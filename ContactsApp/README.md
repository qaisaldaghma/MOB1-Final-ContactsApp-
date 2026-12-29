# Contacts List App

**Course:** Mobile App Development 1  
**Project:** Final Project — Contacts List App  
**Student:** Qais Aldaghma (ID: 1320230835)  
**Instructor:** Ibrahim O. Kaware

## Overview
An Android application built with Java and XML that manages personal contacts locally using **Room Database**, **Repository**, **ViewModel**, **LiveData**, **SharedPreferences**, and **RecyclerView**.

## Features
- **Local Persistence with Room:** Full CRUD operations (Create, Read, Update, Delete) stored permanently in SQLite via Room.
- **MVVM Architecture:** Clean separation using `Entity`, `DAO`, `RoomDatabase`, `Repository`, `ViewModel`, and `LiveData`.
- **RecyclerView with Layout Toggle:** Switch between Linear (list) and Grid (2-column) layouts, persisted across sessions using `SharedPreferences`.
- **Details Screen & Intents:** Uses explicit intents to pass the selected contact ID to `DetailsActivity`, plus implicit intents for calling (`ACTION_DIAL`) and emailing (`ACTION_SENDTO`).
- **Real-Time Search & Swipe-to-Delete:** Live filtering by name or phone number, and swipe left/right to delete contacts.

## Project Structure
- `Contact.java` — Room Entity representing the `contacts_table`.
- `ContactDao.java` — Data Access Object with insert, update, delete, and query methods.
- `ContactDatabase.java` — RoomDatabase singleton with initial sample data seeding.
- `ContactRepository.java` — Abstracts data access between ViewModel and DAO.
- `ContactViewModel.java` — Provides `LiveData` to UI and executes database operations off the main thread.
- `ContactAdapter.java` — `RecyclerView.Adapter` for displaying contact cards.
- `MainActivity.java` — Displays contacts, handles search, Linear/Grid toggle, add dialog, and swipe-to-delete.
- `DetailsActivity.java` — Displays full contact details, Call/Email implicit intents, edit, and delete actions.

## Setup & Build Instructions
1. Open the project in Android Studio.
2. Let Gradle sync all dependencies (Room, Lifecycle, RecyclerView, CardView).
3. Run the app on an emulator or physical device (API 24+).

## Deliverables
- **APK Location:** `app-debug.apk`
- **Demo Video (8–10 mins):** *(Add your Google Drive or YouTube Unlisted link here)*