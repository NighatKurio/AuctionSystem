# 🔨 Online Auction System

A beginner-friendly, role-based Java Swing desktop auction application  
Java · Data Structures & Algorithms · Tab-Separated File Storage

A project demonstrating Data Structures and Algorithms in a desktop auction workflow  


---

## 📌 Overview

The **Online Auction System** is a Java Swing desktop application designed to demonstrate core Data Structures and Algorithms concepts through a practical auction workflow.

The system connects administrators, sellers, and bidders through separate role-based graphical dashboards. It supports auction creation and approval, bidding with wallet escrow, auction settlement, and activity tracking.

All monetary amounts are handled in Pakistani rupees (**Rs**). Project data is saved locally in the `data/` folder as tab-separated text files after every change.

---

## ✨ Features

| Module | Capabilities |
| :--- | :--- |
| **Admin Dashboard** | Review and approve pending auctions; undo actions and inspect the activity log |
| **Seller Dashboard** | Create new auctions; close active auctions and receive winning payment |
| **Bidder Dashboard** | Browse active auctions; place bids; manage wallet funds and view bid history |
| **Bidding & Escrow Rules** | Bidders cannot bid on their own item or when already the highest bidder; bids must be at least the starting price (or highest bid + Rs 100) with sufficient wallet balance; placing a bid locks funds in escrow and refunds outbid users |
| **Account & Access Flow** | First run creates the default administrator account (`admin` / `admin123`); sellers and bidders register directly on the login screen |

---

## 🔄 Auction Lifecycle

```text
Seller creates an auction
          │
          ▼
Waits in pending queue for admin approval
          │
          ▼
Admin approves the auction
          │
          ▼
Auction is active -> Bidders place bids (funds locked in escrow; prior high bidder refunded)
          │
          ▼
Seller closes the auction -> Winner's money is paid to the seller
```

---

## 🧠 Data Structures & Algorithms

The project includes dedicated Java classes under `src/dsa/` (and `src/wallet/`) for the following data structures:

| Data Structure | Where Used / Project Class | Role in System |
| :--- | :--- | :--- |
| **Binary Search Tree** | Users (`UserBST`) | Stores and looks up users by username |
| **Self-Balancing BST (AVL)** | All auctions (`AuctionBST`) | Stores auctions by item ID |
| **Queue (Linked Nodes)** | Pending approvals (`AuctionQueue`) | Holds auctions awaiting admin approval |
| **Stack (Linked Nodes)** | Admin undo + activity log (`ActionStack`) | Supports admin undo and activity logging (action record kept inside `ActionStack`) |
| **Linked List** | Active auctions (`AuctionList`) | Tracks currently active auctions |
| **Linked List** | Bids of an auction (`BidHistory`) | Stores bid history for an auction |
| **Max-Heap (Array)** | Top 10 auctions (`MaxHeap`) | Maintains top 10 auctions |
| **Binary Search Tree** | Daily statistics (`DailyBidStatsBST`) | Organizes daily statistics by date |
| **Linked Lists** | Wallets and transactions (`WalletManager`, `TransactionHistory`) | Manages user wallets and transaction records |

*Note:* Small internal node classes are kept inside their related DSA implementation files where possible, and the action record is kept inside `ActionStack` to avoid an extra source file.

---

## 🛠️ Technology Stack

- **Language:** Java (JDK 17 or newer)
- **GUI Framework:** Java Swing
- **Data Storage:** Local tab-separated text files in `data/`
- **Run Scripts:** Linux/macOS shell script (`run.sh`) and Windows batch script (`run.bat`)

---

## 📁 Project Structure

```text
AuctionSystem/
│
├── src/
│   ├── app/                 Main class, system setup and auction manager
│   ├── gui/                 Login screen and Admin, Seller and Bidder dashboards
│   ├── dsa/                 Linked List, Stack, Queue, BST and MaxHeap implementations
│   ├── models/              User, Item, Auction and Bid classes
│   ├── filehandling/        Saving and loading project data
│   └── wallet/              Wallet, WalletManager and TransactionHistory
│
├── .gitignore
├── README.md
├── run.bat
└── run.sh
```

---

## ⚙️ Getting Started

### 1. Requirements

Before running the application, make sure you have:

- **JDK 17 or newer** installed
- Linux/macOS or Windows environment

Verify your Java installation:

```bash
java -version
javac -version
```

Both commands should report a working Java installation.

### 2. Run the Application

- **Linux/macOS:**

```bash
./run.sh
```

- **Windows:** Double-click `run.bat`.

---

## 🔐 Initial & Registration Access

On first start, the system creates the default administrator account:

| Role | Username | Password |
| :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` |

- **Sellers and Bidders:** Register directly on the login screen.

---

## 💾 Data Storage

- Data is saved in the `data/` folder as tab-separated text files after every change.
- Project data is loaded and saved through the `filehandling` package.

---



*Online Auction System · Java Swing & Data Structures*

Group Members : Name    and 	Roll Number

- Nighat	023-25-0172
- Maryam	023-25-0162
- Areeza	023-25-0152


- Submitted to: Dr. Faheem Akhtar Rajput
- Department of Computer Science
- Sukkur IBA University


## 🎥 Project Demonstration

- Video Presentation:https://drive.google.com/file/d/1CXJizeZEtm3Pyh7JFugJhufBJQ3T9ufd/view?usp=sharing
- The project presentation should demonstrate the application running, explain the design and key implementation choices, and introduce the major workflows and DSA concepts.
