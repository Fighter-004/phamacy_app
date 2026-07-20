import docx
from docx.shared import Pt, Inches
from docx.enum.text import WD_PARAGRAPH_ALIGNMENT
from docx.oxml.ns import qn

def add_heading(doc, text, level):
    doc.add_heading(text, level=level)

def add_paragraph(doc, text, style=None):
    p = doc.add_paragraph(text)
    if style:
        p.style = style
    return p

def main():
    doc = docx.Document()
    
    # i. Title
    title = doc.add_heading('Pharmacy Management System with Geolocation', 0)
    title.alignment = WD_PARAGRAPH_ALIGNMENT.CENTER
    doc.add_paragraph('Project Documentation\n', style='Subtitle').alignment = WD_PARAGRAPH_ALIGNMENT.CENTER
    doc.add_page_break()

    # ii. Table of Contents (Placeholder)
    add_heading(doc, 'Table of Contents', 1)
    doc.add_paragraph('1. Introduction')
    doc.add_paragraph('2. Proposed Solution')
    doc.add_paragraph('3. System Design')
    doc.add_paragraph('4. Development')
    doc.add_paragraph('5. Conclusion')
    doc.add_paragraph('6. References')
    doc.add_page_break()

    # iii. Introduction
    add_heading(doc, '1. Introduction', 1)
    add_heading(doc, '1.1 Problem Statement', 2)
    doc.add_paragraph(
        "Many patients face challenges locating specific prescribed medications across different pharmacies. "
        "Traditionally, this requires physically visiting multiple pharmacies or calling them individually, which is time-consuming and inefficient. "
        "Similarly, pharmacy owners lack a centralized digital platform to broadcast their inventory to local patients, "
        "relying instead on walk-in customers."
    )
    add_heading(doc, '1.2 Objectives', 2)
    doc.add_paragraph("- To develop a centralized mobile platform connecting patients and pharmacies.")
    doc.add_paragraph("- To digitize pharmacy inventories so that customers can search for specific medicines.")
    doc.add_paragraph("- To implement a geolocation service that calculates the distance between the customer and the pharmacy.")
    doc.add_paragraph("- To provide an interactive map interface for pharmacy owners to pinpoint their exact location.")

    # iv. Proposed Solution
    add_heading(doc, '2. Proposed Solution', 1)
    doc.add_paragraph(
        "The proposed solution is an Android-based Pharmacy Management System. The application provides three distinct user roles: "
        "System Admin, Pharmacy Owner, and Customer. Pharmacy owners can digitize their stock and register their pharmacy's precise GPS coordinates via an interactive map. "
        "Customers can search for a medicine, and the system will query the database to display a list of pharmacies stocking the medicine, "
        "sorted by distance. The app utilizes OpenStreetMap (osmdroid) for mapping to avoid expensive API keys while providing high-quality geographic data."
    )

    # v. System Design
    add_heading(doc, '3. System Design', 1)
    doc.add_paragraph("The system follows a Model-View-Controller (MVC) architecture pattern.")
    
    add_heading(doc, '3.1 Database Schema', 2)
    doc.add_paragraph("The local SQLite database consists of four main tables:")
    doc.add_paragraph("- Users: Stores credentials, roles, and contact info.")
    doc.add_paragraph("- Pharmacy: Stores pharmacy details including latitude and longitude.")
    doc.add_paragraph("- Medicines: Links to the pharmacy and stores medicine category, quantity, and price.")
    doc.add_paragraph("- Favorites: Allows users to save specific medicines.")

    add_heading(doc, '3.2 User Interface Design', 2)
    doc.add_paragraph(
        "The UI features a custom 'Clinical Clarity' theme utilizing Glassmorphism design principles. "
        "Bottom navigation bars replace legacy side-drawers for ergonomic, one-handed use. "
        "Search results are displayed as premium card views with distance calculation banners."
    )
    
    doc.add_paragraph("\n[Insert Screenshot: Pharmacy Owner Profile]")
    doc.add_paragraph("[Insert Screenshot: Pharmacy Owner Dashboard]")

    # vi. Development
    add_heading(doc, '4. Development', 1)
    doc.add_paragraph("The application was developed in Java using Android Studio. Below are key code snippets illustrating core functionalities.")
    
    add_heading(doc, '4.1 SQLite Geolocation Search', 2)
    doc.add_paragraph("The following code demonstrates how the application retrieves pharmacies and their GPS coordinates from the database:")
    code_1 = (
        "public Cursor searchMedicinesWithCoords(String keyword) {\n"
        "    return getReadableDatabase().rawQuery(\n"
        "        \"SELECT m.id, m.name, m.category, m.price, \" +\n"
        "        \"       p.name, p.address, p.phone, p.latitude, p.longitude \" +\n"
        "        \"FROM medicines m \" +\n"
        "        \"INNER JOIN pharmacy p ON m.pharmacy_id = p.id \" +\n"
        "        \"WHERE m.name LIKE ?\",\n"
        "        new String[]{\"%\" + keyword + \"%\"}\n"
        "    );\n"
        "}"
    )
    p_code1 = doc.add_paragraph(code_1)
    
    add_heading(doc, '4.2 OpenStreetMap Integration', 2)
    doc.add_paragraph("To render maps without API keys, osmdroid was implemented with a custom User-Agent to comply with OpenStreetMap policies:")
    code_2 = (
        "// Initialize osmdroid configuration\n"
        "Configuration.getInstance().load(getApplicationContext(), "
        "PreferenceManager.getDefaultSharedPreferences(getApplicationContext()));\n"
        "Configuration.getInstance().setUserAgentValue(\"com.example.patientapp\");\n\n"
        "// Setup Map Center\n"
        "GeoPoint point = new GeoPoint(lat, lng);\n"
        "mapView.getController().setCenter(point);\n"
        "mapView.getController().setZoom(16.0);"
    )
    p_code2 = doc.add_paragraph(code_2)
    
    doc.add_paragraph("\n[Insert Screenshot: System Admin Reports Page]")
    doc.add_paragraph("[Insert Screenshot: System Admin Manage Medicines Page]")
    doc.add_paragraph("[Insert Screenshot: Pharmacy Owner Inventory Page]")

    # vii. Conclusion
    add_heading(doc, '5. Conclusion', 1)
    doc.add_paragraph(
        "The Pharmacy Management System successfully achieves its goal of bridging the gap between pharmacies and patients. "
        "By utilizing local databases and open-source mapping technologies, the application is robust, highly functional, and cost-effective."
    )
    add_heading(doc, '5.1 Challenges Encountered', 2)
    doc.add_paragraph(
        "1. OpenStreetMap 403 Access Blocked: Initial map requests were blocked by volunteer-run servers. This was resolved by injecting a custom User-Agent into the osmdroid configuration.\n"
        "2. Dynamic Intent Routing: Navigating to Pharmacy Details from the Home screen versus the Search Results required dynamic UI adjustments to hide medicine-specific views when no medicine context was present."
    )
    add_heading(doc, '5.2 Recommendations', 2)
    doc.add_paragraph(
        "Future iterations of the application should consider migrating the SQLite database to a cloud-based solution like Firebase or Supabase "
        "to allow real-time synchronization across multiple devices. Additionally, an integrated payment gateway could facilitate online orders."
    )

    # viii. References
    add_heading(doc, '6. References', 1)
    doc.add_paragraph("1. Android Developers Documentation. Available at: https://developer.android.com/")
    doc.add_paragraph("2. Osmdroid Wiki and Documentation. Available at: https://github.com/osmdroid/osmdroid/wiki")
    doc.add_paragraph("3. OpenStreetMap Tile Usage Policy. Available at: https://operations.osmfoundation.org/policies/tiles/")
    
    doc.save('/home/serveraugx/Desktop/Update/phamacy_app/Patient.docx')
    print("Document created successfully at /home/serveraugx/Desktop/Update/phamacy_app/Patient.docx")

if __name__ == '__main__':
    main()
