# Mini Packet Tracer in Java

## Overview

Mini Packet Tracer is a desktop application that allows users to design and simulate simple computer networks on Layer 2. Users can add networking devices such as PCs or switches, connect them visually, and test basic communication between devices by sending ICMP or ARP packets. It’s a lightweight simulation tool.

## Manual (CLI)

> TLDR: Create nodes -> Connect interfaces -> Ping to some ip -> Show device information for updated ARP table. Next time, ICMP will be sent and not ARP.

**<p style="text-align: center;">Scenario 1: (Send ping request from pc1 to pc2):</p>**

<p style="text-align: center;">PC1 <-> PC2</p>

- `create computer pc1`

(create node of type "computer" and name it "pc1")

- `create computer pc2`

(create node of type "computer") and name it "pc2"

- `connect pc1:pc1_eth0 pc2:pc2_eth0`

(connect interface "pc1_eth0" at "pc1" to "pc2_eth0" at "pc2")

- `show pc2`

(show detailed information about "pc2")

- `ping pc1 <pc2 IP address>`

(sends ARP packet from node "pc1" to the address "pc2 IP address" because "pc2 IP address" isn't in ARP table)

- `show pc1`

(show detailed information about "pc1" with updated ARP table if ICMP was successful)

- `ping pc1 <pc2 IP address>`

(sends ICMP packet from node "pc1" to the address "pc2 IP address" because "pc2 IP address" is in ARP table)

**<p style="text-align: center;">Scenario 2: (Send ping request from pc1 to pc2 through switch sw1)</p>**

<p style="text-align: center;">PC1 <-> SW1 <-> PC2</p>

- `create computer pc1`
- `create computer pc2`
- `create switch sw1`
- `connect pc1:pc1_eth0 sw1:sw1__port1`
- `connect pc2:pc2_eth0 sw1:sw1__port2`
- `ping pc1 <pc2 IP Address>`

**<p style="text-align: center;">Scenario 3: (More complex topologies)</p>**

<div><img src="image.png" alt="drawing" width="500"/></div>

**User Stories**

- **Phase 1 (Basic Model and User Interaction)**

  - ![](https://placehold.co/15x15/AAFF00/AAFF00.png) Users must be able to add network nodes (PC, switch)

  - ![](https://placehold.co/15x15/AAFF00/AAFF00.png) Users must be able to view the list of nodes in the network
  - ![](https://placehold.co/15x15/AAFF00/AAFF00.png) Users must be able to connect two and more nodes
  - ![](https://placehold.co/15x15/AAFF00/AAFF00.png) Users must be able to remove a node from the network
  - ![](https://placehold.co/15x15/AAFF00/AAFF00.png) Users must be able to send the data traffic (packets) from node to node
  - ![](https://placehold.co/15x15/dbd50f/dbd50f.png) Users must be able to see the success message when packet is transferred.

- **Phase 2 (Data Persistence)**

  - ![](https://placehold.co/15x15/AAFF00/AAFF00.png) As a user, I want to have the option to save my network state
  - ![](https://placehold.co/15x15/AAFF00/AAFF00.png) As a user, I want to load my network state from a json file (but omit ARP table values)

- **Phase 3 (GUI)**

  - GUI must include a panel in which all the nodes that have already been added to the network are displayed on canvas

  - I want to have a button that can be used to add a node to the network

  - I want to be able to show the connections between nodes in the network

  - As a user, I want to be able to load and save the state of the application using the menu item

- **Phase 4 (Logging)**

## Instructions for End User

- You can view the panel that displays the nodes that have already been added to the network by looking at the canvas panel on the right side of the GUI.
  Whenever you select a node in the table, the canvas will display that node (PC or Switch) centered on the panel.

- You can generate the first required action related to the user story “adding multiple nodes to a network” by selecting “Add PC” or “Add Switch” from the Tools side panel.
  Clicking either button immediately inserts a new node into the network and updates the tables and the canvas.

- You can generate the second required action related to the user story “adding multiple nodes to a network” by selecting the "Delete" tool that will allow to delete the node that is no longer needed.

- You can locate my visual component (the required visual enhancement) on the right side of the window, where the canvas panel displays the highlighted node using its associated icon (pc.png or switch.png).
  This panel updates dynamically based on which node you select in the table.

- You can save the state of my application by opening the File menu in the menu bar and selecting Save.
  The full network (nodes, interfaces, connections, ARP tables) will be written to a .json file at /data folder.

- You can reload the state of my application by choosing Load from the File menu.
  Select the previously saved .json file, and the application will reconstruct the entire network exactly as it was.

## Phase 4: Task 2

Representative sample of the events that occur when your program runs:

- X is added into Y: new node creation is logged
- X is removed from Y: existing node removal is logged
- Entire state is saved to a json file
- Entire state is loaded from a json file

## Phase 4: Task 3

I think, the way I handle protocol operations (ICMP and ARP) could be improved. At the current implementation, my Node.java is aware both about the different types of protocols and about the protocol interface itself. However, node.java should logically be only aware of the procols it can use and not about how to make a protocol.

I would just tweak a little how protocol types store its protocol handlers.


