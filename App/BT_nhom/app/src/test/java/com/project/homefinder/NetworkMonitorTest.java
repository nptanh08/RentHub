package com.project.homefinder;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.project.homefinder.core.util.NetworkMonitor;

import org.junit.Test;

/**
 * Bài kiểm thử Unit Test cho hệ thống giám sát kết nối mạng (Network Connectivity Monitor).
 */
public class NetworkMonitorTest {

    @Test
    public void testIsNetworkAvailable_NullContext_ReturnsFalse() {
        boolean available = NetworkMonitor.isNetworkAvailable(null);
        assertFalse("Khi Context là null, kết quả kiểm tra mạng phải là false an toàn", available);
    }
}

