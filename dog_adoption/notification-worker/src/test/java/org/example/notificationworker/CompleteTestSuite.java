package org.example.notificationworker;

import org.example.notificationworker.listen.AuditListenerTest;
import org.example.notificationworker.listen.NotifyListenerTest;
import org.example.notificationworker.notify.EmailNotifierTest;
import org.example.notificationworker.notify.LogNotifierTest;
import org.example.notificationworker.notify.NotifierFactoryTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/** Runs every notification-worker unit and acceptance test (the acceptance test needs Docker running). */
@Suite
@SelectClasses({
        // Unit tests
        NotifierFactoryTest.class,
        EmailNotifierTest.class,
        LogNotifierTest.class,
        NotifyListenerTest.class,
        AuditListenerTest.class,

        // Acceptance tests, one class per use case
        UC5GetNotifiedAcceptanceTest.class
})
public class CompleteTestSuite {
}
