# skuDB JDBC Driver (`org.sku.jdbc`)

A pure-Java **Type 4 JDBC driver** for [**skuDB**](https://github.com), a custom C++ B+ Tree relational database server. It communicates directly with `skuDB` over raw TCP sockets using a custom Big-Endian, length-prefixed binary wire protocol—no native libraries or JNI required.

---

## Features

* **Pure Java (Type 4):** Connects directly to `skuDB` over `java.net.Socket` with `TCP_NODELAY` enabled for low-latency query execution.
* **JDBC 4.0 Auto-Discovery (SPI):** Automatically registers with `java.sql.DriverManager` via `META-INF/services/java.sql.Driver` (no `Class.forName()` required).
* **Standard JDBC API:** Full support for `DriverManager`, `Connection`, `Statement`, and `ResultSet` (`executeQuery`, `executeUpdate`, `execute`, `isValid`, and `SQLException` propagation).
* **Binary Wire Framing:** Deterministic Big-Endian framing (`DataInputStream` / `DataOutputStream`) matching the C++ server's `htonl`/`ntohl` serialization.
* **Thread-Safe Transport:** Synchronized socket framing in `SkuWireClient` prevents frame interleaving when a connection is shared across threads.
* **Handshake & Liveness:** Verifies server availability with a `PING` frame on connect and during `Connection.isValid()`.

---

## Prerequisites

* **Java 17+** (uses `record` types and switch expressions)
* A running **`skuDB` server** instance:
  ```bash
  ./sku.out mydata.db --server 6767
---

## To Use `sku-jdbc` in your Project 
[![](https://jitpack.io/v/Shikharishere/sku-jdbc.svg)](https://jitpack.io/#Shikharishere/sku-jdbc)
