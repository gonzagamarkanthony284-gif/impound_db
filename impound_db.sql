-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 13, 2025 at 02:19 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `impound_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `active_lot`
--

CREATE TABLE `active_lot` (
  `id` int(11) NOT NULL,
  `plate_number` varchar(50) NOT NULL,
  `owner_name` varchar(100) NOT NULL,
  `vehicle_type` varchar(50) NOT NULL,
  `base_fine` decimal(10,2) NOT NULL,
  `daily_fee` decimal(10,2) NOT NULL,
  `date_impounded` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `active_lot`
--

INSERT INTO `active_lot` (`id`, `plate_number`, `owner_name`, `vehicle_type`, `base_fine`, `daily_fee`, `date_impounded`) VALUES
(1, '01234', 'Wen', 'Motorcycle', 1500.00, 200.00, '2025-12-13 11:32:26'),
(3, '1456', 'Sebastian', 'Motorcycle', 1500.00, 200.00, '2025-12-13 11:56:41'),
(4, 'AD-HD', 'Xanti', 'Motorcycle', 1500.00, 200.00, '2025-12-13 12:03:03'),
(5, 'WAP-456', 'Sugar', 'Motorcycle', 1500.00, 200.00, '2025-12-13 12:05:48');

-- --------------------------------------------------------

--
-- Table structure for table `history_log`
--

CREATE TABLE `history_log` (
  `id` int(11) NOT NULL,
  `plate_number` varchar(50) NOT NULL,
  `owner_name` varchar(100) NOT NULL,
  `vehicle_type` varchar(50) NOT NULL,
  `days_held` int(11) NOT NULL,
  `total_paid` decimal(10,2) NOT NULL,
  `date_released` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `history_log`
--

INSERT INTO `history_log` (`id`, `plate_number`, `owner_name`, `vehicle_type`, `days_held`, `total_paid`, `date_released`) VALUES
(1, '1245', 'Wen', 'Sedan', 1, 1700.00, '2025-12-13 11:57:09');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `active_lot`
--
ALTER TABLE `active_lot`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `plate_number` (`plate_number`);

--
-- Indexes for table `history_log`
--
ALTER TABLE `history_log`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `active_lot`
--
ALTER TABLE `active_lot`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `history_log`
--
ALTER TABLE `history_log`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
