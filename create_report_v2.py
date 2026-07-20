import docx
from docx.shared import Pt, Inches
from docx.enum.text import WD_PARAGRAPH_ALIGNMENT

def add_heading(doc, text, level):
    doc.add_heading(text, level=level)

def add_paragraph(doc, text, bold=False):
    p = doc.add_paragraph()
    run = p.add_run(text)
    if bold:
        run.bold = True
    return p

def main():
    doc = docx.Document()
    
    # Title Page
    title = doc.add_heading('PHARMACY MANAGEMENT SYSTEM PROJECT DOCUMENTATION\n', 0)
    title.alignment = WD_PARAGRAPH_ALIGNMENT.CENTER
    
    doc.add_paragraph('Prepared By:  Suhayb Said Swalehe (24BCS001)     Salma Abdi Naim (24BCS019)\n')
    doc.add_paragraph('Course:          Mobile Design Application and Development\n')
    doc.add_paragraph('Department:  Department of Computer Science and Information Technology\n')
    doc.add_paragraph('Institution:     The State University of Zanzibar\n')
    doc.add_paragraph('Supervisor:    Dr Haji Ali\n\n')
    doc.add_paragraph('Date: July 2026').alignment = WD_PARAGRAPH_ALIGNMENT.CENTER
    
    doc.add_page_break()

    # Table of Contents
    add_heading(doc, 'Table of Contents', 1)
    toc_items = [
        "CHAPTER ONE: INTRODUCTION",
        "1.1 Background",
        "1.2 Problem Statement",
        "1.3 Project Objectives",
        "1.3.1 General Objective",
        "1.3.2 Specific Objectives",
        "1.4 Scope of the Project",
        "1.5 Significance of the Project",
        "CHAPTER TWO: PROPOSED SOLUTION",
        "CHAPTER THREE: SYSTEM DESIGN",
        "3.1 Architectural Design",
        "3.2 Database Schema",
        "3.3 User Interface (UI) Design",
        "3.4 System Workflow",
        "CHAPTER FOUR: DEVELOPMENT",
        "4.1 Technologies Used",
        "4.2 System Features",
        "4.3 Core Code Implementation",
        "4.4 Installation Instructions",
        "4.5 Testing",
        "CHAPTER FIVE: CONCLUSION",
        "5.1 Challenges Encountered",
        "5.2 Recommendations",
        "5.3 Future Improvements",
        "REFERENCES"
    ]
    for item in toc_items:
        doc.add_paragraph(item)
    
    doc.add_page_break()

    # Table of Figures
    add_heading(doc, 'Table of Figures', 1)
    doc.add_paragraph('Figure 1: Pharmacy Owner Profile')
    doc.add_paragraph('Figure 2: Pharmacy Owner Inventory Page')
    doc.add_paragraph('Figure 3: Pharmacy Owner Dashboard')
    doc.add_paragraph('Figure 4: System Admin Reports Page')
    doc.add_paragraph('Figure 5: System Admin Manage Medicines')
    
    doc.add_page_break()

    # CHAPTER ONE: INTRODUCTION
    add_heading(doc, 'CHAPTER ONE: INTRODUCTION', 1)
    
    add_heading(doc, '1.1 Background', 2)
    doc.add_paragraph(
        "Many patients face challenges locating specific prescribed medications across different pharmacies. "
        "Traditionally, this requires physically visiting multiple pharmacies or calling them individually, which is time-consuming and inefficient. "
        "Similarly, pharmacy owners lack a centralized digital platform to broadcast their inventory to local patients, relying instead on walk-in customers."
    )
    
    add_heading(doc, '1.2 Problem Statement', 2)
    doc.add_paragraph("- Lack of a centralized platform connecting patients with nearby pharmacies.")
    doc.add_paragraph("- Patients struggle to locate specific medicines, leading to delayed treatments.")
    doc.add_paragraph("- Pharmacies lack an affordable digital platform to display their stock to the local community.")
    
    add_heading(doc, '1.3 Project Objectives', 2)
    add_heading(doc, '1.3.1 General Objective', 3)
    doc.add_paragraph("To develop an Android-based Pharmacy Management System that assists patients in easily finding medicines and helps pharmacies digitize their inventory.")
    
    add_heading(doc, '1.3.2 Specific Objectives', 3)
    doc.add_paragraph("- To provide a modern, easy-to-use interface for both customers and pharmacy owners.")
    doc.add_paragraph("- To implement a secure local database (SQLite) for storing users, pharmacies, and medicines.")
    doc.add_paragraph("- To implement a geolocation service using OpenStreetMap (osmdroid) to calculate distances.")
    doc.add_paragraph("- To allow pharmacy owners to register their exact location visually by dropping a pin on an interactive map.")
    
    add_heading(doc, '1.4 Scope of the Project', 2)
    doc.add_paragraph("The system focuses on helping the local community access medication efficiently. The application allows users to:")
    doc.add_paragraph("- Register and login securely via role-based access (Customer, Pharmacy Owner, Admin).")
    doc.add_paragraph("- Pharmacy owners can add, edit, and delete medicines.")
    doc.add_paragraph("- Customers can search for a medicine and view a list of nearby pharmacies stocking it, sorted by distance.")
    doc.add_paragraph("- Support offline management and fast querying using SQLite.")
    doc.add_paragraph("\nThe system does not include:")
    doc.add_paragraph("- Online synchronization / cloud backups.")
    doc.add_paragraph("- Integrated payment gateways for purchasing medication directly.")
    
    add_heading(doc, '1.5 Significance of the Project', 2)
    add_paragraph(doc, 'Patients:', bold=True)
    doc.add_paragraph("- Helps quickly locate essential medication, saving time and potentially saving lives.")
    doc.add_paragraph("- Provides exact distance calculations to nearby pharmacies.")
    add_paragraph(doc, 'Pharmacy Owners:', bold=True)
    doc.add_paragraph("- Increases business reach by broadcasting inventory to local customers digitally.")
    doc.add_paragraph("- Provides a clean dashboard to track total medicines and low stock.")
    add_paragraph(doc, 'Researchers:', bold=True)
    doc.add_paragraph("- Provides a foundation for studying the integration of open-source mapping (OpenStreetMap) within health-tech systems.")

    # CHAPTER TWO: PROPOSED SOLUTION
    add_heading(doc, 'CHAPTER TWO: PROPOSED SOLUTION', 1)
    doc.add_paragraph(
        "The proposed solution is a location-aware Android mobile application. It features three user roles: System Admin, Pharmacy Owner, and Customer. "
        "The application utilizes SQLite to manage local inventory and OpenStreetMap (osmdroid) for mapping without requiring expensive Google API keys. "
        "When a customer searches for a drug, the system computes the Haversine distance from the user's current GPS location to all pharmacies stocking the drug, "
        "returning a sorted list of highly detailed UI cards."
    )

    # CHAPTER THREE: SYSTEM DESIGN
    add_heading(doc, 'CHAPTER THREE: SYSTEM DESIGN', 1)
    
    add_heading(doc, '3.1 Architectural Design', 2)
    doc.add_paragraph("The system follows a Model-View-Controller (MVC) architecture pattern.")
    add_paragraph(doc, 'Model:', bold=True)
    doc.add_paragraph("Contains the DatabaseHelper class to manage data and communicate with the SQLite database.")
    add_paragraph(doc, 'View:', bold=True)
    doc.add_paragraph("Consists of XML layouts built with 'Clinical Clarity' premium glassmorphism design.")
    add_paragraph(doc, 'Controller:', bold=True)
    doc.add_paragraph("Contains Activities responsible for application logic (e.g., SearchActivity, PharmacyDetailsActivity).")
    
    add_heading(doc, '3.2 Database Schema', 2)
    doc.add_paragraph("The Application uses SQLite.")
    doc.add_paragraph("Users Table: user_id (PK), name, email, password, role")
    doc.add_paragraph("Pharmacy Table: pharmacy_id (PK), owner_id (FK), name, address, phone, latitude, longitude")
    doc.add_paragraph("Medicines Table: medicine_id (PK), pharmacy_id (FK), name, category, quantity, price")
    doc.add_paragraph("Favorites Table: fav_id (PK), user_id (FK), medicine_id (FK)")
    
    add_heading(doc, '3.3 User Interface (UI) Design', 2)
    doc.add_paragraph("The system contains the following interfaces:")
    doc.add_paragraph("- LoginActivity.java: Handles user sign-in and role-based routing.")
    doc.add_paragraph("- RegisterActivity.java: Allows new users to create accounts.")
    doc.add_paragraph("- MainActivity.java: The main dashboard providing quick actions and nearby pharmacies.")
    doc.add_paragraph("- SearchActivity.java: A dynamic screen for querying medicines, rendering custom cards showing distance to the pharmacy.")
    doc.add_paragraph("- PharmacyDetailsActivity.java: Provides a detailed view with an interactive osmdroid map pointing to the exact pharmacy location.")
    doc.add_paragraph("- CreatePharmacyActivity.java: Allows pharmacy owners to register their exact location visually by tapping on a map.")
    
    doc.add_paragraph("\n[Insert Figure 1: Pharmacy Owner Profile Here]")
    doc.add_paragraph("[Insert Figure 2: Pharmacy Owner Inventory Page Here]")
    doc.add_paragraph("[Insert Figure 3: Pharmacy Owner Dashboard Here]")
    doc.add_paragraph("[Insert Figure 4: System Admin Reports Page Here]")
    doc.add_paragraph("[Insert Figure 5: System Admin Manage Medicines Here]\n")

    add_heading(doc, '3.4 System Workflow', 2)
    doc.add_paragraph("1. User registers as either a Customer or Pharmacy Owner.")
    doc.add_paragraph("2. User logs in. The system routes them to their specific dashboard.")
    doc.add_paragraph("3. Pharmacy Owner uses an interactive map to register their shop, then adds medicines to their inventory.")
    doc.add_paragraph("4. Customer uses the Search Engine to type a medicine name.")
    doc.add_paragraph("5. System queries SQLite, calculates distances, and displays sorted results.")
    doc.add_paragraph("6. Customer taps a result to view an interactive map pointing directly to the pharmacy.")

    # CHAPTER FOUR: DEVELOPMENT
    add_heading(doc, 'CHAPTER FOUR: DEVELOPMENT', 1)
    
    add_heading(doc, '4.1 Technologies Used', 2)
    doc.add_paragraph("- Java (JDK 17): Application development")
    doc.add_paragraph("- Android Studio: IDE")
    doc.add_paragraph("- XML: User Interface Design")
    doc.add_paragraph("- SQLite: Local Database Storage")
    doc.add_paragraph("- Osmdroid SDK: OpenStreetMap rendering and geolocation")
    
    add_heading(doc, '4.2 System Features', 2)
    doc.add_paragraph("- User Registration and Login")
    doc.add_paragraph("- Visual Map-Based Pharmacy Registration")
    doc.add_paragraph("- Medicine Inventory Management")
    doc.add_paragraph("- Haversine Distance Calculation Engine")
    doc.add_paragraph("- Bookmark / Favorites System")
    doc.add_paragraph("- Custom 'Clinical Clarity' Premium UI")
    
    add_heading(doc, '4.3 Core Code Implementation', 2)
    doc.add_paragraph("To bypass expensive API key limitations, osmdroid was integrated with a custom User-Agent to comply with OpenStreetMap volunteer policies:")
    doc.add_paragraph(
        "Configuration.getInstance().setUserAgentValue(\"com.example.patientapp\");\n"
        "GeoPoint point = new GeoPoint(lat, lng);\n"
        "Marker marker = new Marker(mapView);\n"
        "marker.setPosition(point);\n"
        "mapView.getOverlays().add(marker);"
    )
    
    add_heading(doc, '4.4 Installation Instructions', 2)
    doc.add_paragraph("1. Install Android Studio.")
    doc.add_paragraph("2. Open the project.")
    doc.add_paragraph("3. Sync Gradle files to download the osmdroid dependency.")
    doc.add_paragraph("4. Build the project.")
    doc.add_paragraph("5. Connect an Android device with Location Services enabled.")
    doc.add_paragraph("6. Click Run.")
    
    add_heading(doc, '4.5 Testing', 2)
    add_heading(doc, '4.5.1 Functional Testing', 3)
    doc.add_paragraph("Verified: User registration, Login, Map Rendering, Distance Calculation accuracy, and CRUD operations on the SQLite database.")
    add_heading(doc, '4.5.2 Usability Testing', 3)
    doc.add_paragraph("Users successfully navigated the application using the modernized Bottom Navigation bar, without training.")
    add_heading(doc, '4.5.3 Performance Testing', 3)
    doc.add_paragraph("The application performed efficiently, loading the osmdroid tiles smoothly on Android 8.0 and above.")

    # CHAPTER FIVE: CONCLUSION
    add_heading(doc, 'CHAPTER FIVE: CONCLUSION', 1)
    doc.add_paragraph(
        "The Pharmacy Management System successfully addresses the problem of fragmented medical availability by providing patients with an organized, "
        "location-aware search engine. The application improves response times in medical emergencies and helps local pharmacies digitize affordably."
    )
    
    add_heading(doc, '5.1 Challenges Encountered', 2)
    doc.add_paragraph("- OpenStreetMap 403 Access Blocked errors due to default User-Agent strings. Resolved by setting a hardcoded package name.")
    doc.add_paragraph("- Ensuring smooth UI updates when activities are launched via direct intents versus deep-links.")
    doc.add_paragraph("- Calculating distances rapidly without blocking the UI thread.")
    
    add_heading(doc, '5.2 Recommendations', 2)
    doc.add_paragraph("- Cloud synchronization using Firebase to allow multiple devices to sync data.")
    doc.add_paragraph("- Google Maps API fallback for regions with poor OpenStreetMap coverage.")
    doc.add_paragraph("- Push notifications to alert customers when out-of-stock medicines are restocked.")
    
    add_heading(doc, '5.3 Future Improvements', 2)
    doc.add_paragraph("- In-app payment processing for reserving medications.")
    doc.add_paragraph("- iOS compatibility via Flutter or React Native rewrite.")
    doc.add_paragraph("- AI-powered prescription reading using device camera.")

    # REFERENCES
    add_heading(doc, 'REFERENCES', 1)
    doc.add_paragraph("1. Android Developers (2024). Android Architecture Components.")
    doc.add_paragraph("2. SQLite Documentation (2024).")
    doc.add_paragraph("3. Osmdroid Wiki and Documentation (2024). Available at: https://github.com/osmdroid/osmdroid/wiki")
    doc.add_paragraph("4. OpenStreetMap Tile Usage Policy. Available at: https://operations.osmfoundation.org/policies/tiles/")

    doc.save('/home/serveraugx/Desktop/Update/phamacy_app/Patient.docx')
    print("Pharmacy Report Document generated successfully!")

if __name__ == '__main__':
    main()
