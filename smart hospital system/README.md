# Smart Hospital Management System

A Java Swing application for managing hospital patients, doctors, appointments, queues, consultations, prescriptions, pharmacy stock, billing, and reports. The project is organized into UI, application/security, service/domain, and persistence layers.

## Requirements

- JDK 21 or newer
- No third-party runtime dependencies

## Build and run

From this directory (`smart hospital system`), build and run the test suite with Maven:

```sh
mvn test
java -cp target/classes Main
```

The application reads and writes CSV files in the repository's `data/` folder when launched from the repository or its `smart hospital system` project directory. Backups are stored in `data/backup/`.

For a standalone copy of the project, the default is `data/` in the working directory. To choose a location explicitly, start Java with `-Dcareflow.dataDir=/absolute/path/to/data`. Existing data in another folder is left untouched. Review both folders before moving any records.

Changes to CSV files are picked up when the application next reads the data. Invalid records and duplicate IDs or configured business keys are reported. Saving is blocked until the file is corrected or you confirm Clean CSV. Cleaning preserves a copy of the original file beside it.

User accounts are stored in `data/users.csv`. The file contains each username, role, active state, granted permissions, and a salted PBKDF2 password hash; plaintext passwords are never written. The first launch creates the administrator account and saves it to this file.

On a fresh run, sign in with:

- Username: `admin`
- Password: `Admin123!`

## Architecture notes

- Each screen follows a view/panel/presenter separation.
- Services enforce business rules and return `Result`; file failures use `StorageException`.
- UI actions and service calls run synchronously on Swing's event-dispatch thread; the application does not create worker threads.
- `UnitOfWork` snapshots and atomic CSV replacement provide rollback and persistence without concurrent execution.
- Project enums are represented as named value classes. Typed collections are retained.
- Appointments lists bookings on all dates. A newly booked appointment is selected after the list refreshes.
- To open a consultation, check in the appointment, select its queue row, call the patient, then select Start Consultation. An active consultation can be reopened from the queue.
- In a consultation, choose Add Item and enter the medication, dosage, frequency, duration and quantity. Complete Visit displays the generated prescription and consultation IDs.
- Pharmacy has a Prescriptions tab for viewing pending prescriptions or entering an Rx ID. It shows the linked consultation, appointment and item details.
- Older items marked FREE_TEXT have no inventory link. Select the item and choose Link and Dispense only after confirming the medication and prescribed details against the original order. The app does not infer a medicine or dose from the text.
- Pharmacy staff can add medication to inventory from the Pharmacy screen. Prescriptions are entered during a consultation.
- Design patterns and advanced failure scenarios are documented in [`docs/SCENARIOS_AND_PATTERNS.md`](docs/SCENARIOS_AND_PATTERNS.md).

## Billing, patients and reports

- Dispensing records the quantity and inventory price at the time of dispensing in `data/medication-charges.csv`. A new invoice for the completed visit includes those charges. Later dispenses are added to an existing invoice.
- For an older invoice, load it in Billing and choose **Sync Medicines**. Check for manually entered medicine charges first. Earlier dispenses without a saved price use the current inventory price, which is labeled on the invoice.
- A payment smaller than the remaining balance changes the invoice to **PARTIALLY_PAID**. Financial Summary counts these invoices separately, and Unpaid Balances includes their remaining amounts. Financial reports filter by invoice creation date.
- In Patients, select a row and choose **Deactivate Selected** or **Activate Selected**. Inactive patients cannot book new appointments. Existing appointments remain unchanged.
- In Reports, choose a report and optionally enter dates as `yyyy-MM-dd`. Results appear in a table with totals below it. Low Stock shows current inventory and does not use a date range.

## Patient history, prescriptions and invoice lookup

- Start a visit from the Patient Queue to see the patient's previous consultations, most recent first, with recorded diagnoses, notes and vital signs.
- Enter allergies when registering a patient. For an existing patient, select the row in Patients and choose **Edit Allergies**. Older patient CSV files remain readable and gain the allergies column on the next save. A blank field displays as **Not recorded**.
- When adding a prescription item, **Fixed schedule** calculates the stock quantity from the explicitly entered stock units per dose, doses per day and duration. Confirm that the unit matches inventory. Use **Other schedule** to enter the prescribed details and quantity when that calculation does not apply.
- Pharmacy shows prescribed, dispensed and remaining quantities. **Dispense Remaining** uses the remaining prescribed amounts after confirmation. **Dispense Selected Amount** records a partial dispense for one linked item.
- Billing lists invoice IDs, patient IDs, visits, statuses and balances under **Find invoice**. Use **Open Selected** to load one.
- **Refresh** in Reports regenerates the selected report using the current date filters.
