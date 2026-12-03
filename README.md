# Online Auction System (Java Swing)

A beginner-friendly desktop auction program. Needs JDK 17 or newer.

## Run
- Linux/macOS: `./run.sh`
- Windows: double-click `run.bat`

The first start creates the admin account: **admin / admin123**.
Sellers and bidders register on the login screen. All money is in Pakistani rupees (Rs).

## Package structure

```text
src/
├── app/                 Main class, system setup and auction manager
├── gui/                 Login screen and Admin, Seller and Bidder dashboards
├── dsa/                 Linked List, Stack, Queue, BST and MaxHeap implementations
├── models/              User, Item, Auction and Bid classes
├── filehandling/        Saving and loading project data
└── wallet/              Wallet, WalletManager and TransactionHistory
```

Small internal node classes are kept inside their related DSA implementation files where possible. The action record is also kept inside `ActionStack` to avoid an extra source file.

## How it works
1. Seller creates an auction -> it waits for the admin (pending queue).
2. Admin approves it -> it is active and bidders can bid.
3. Bid rules: not your own item, not already the highest bidder, at least the starting price
   (or highest bid + Rs 100), and enough money in the wallet.
4. A bid locks the money in escrow. If someone outbids you, your money comes back.
5. The seller closes the auction -> the winner's money is paid to the seller.

## Data structures used
| Where | Data structure |
|---|---|
| Users | Binary search tree by username (`UserBST`) |
| All auctions | Self-balancing binary search tree (AVL) by item id (`AuctionBST`) |
| Pending approvals | Queue with linked nodes (`AuctionQueue`) |
| Admin undo + activity log | Stack with linked nodes (`ActionStack`) |
| Active auctions | Linked list (`AuctionList`) |
| Bids of an auction | Linked list (`BidHistory`) |
| Top 10 auctions | Max-heap in an array (`MaxHeap`) |
| Daily statistics | Binary search tree by date (`DailyBidStatsBST`) |
| Wallets and transactions | Linked lists (`WalletManager`) |

## Data storage
Data is saved in the `data/` folder as tab-separated text files after every change.
