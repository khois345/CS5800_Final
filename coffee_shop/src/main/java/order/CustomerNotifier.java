package order;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class CustomerNotifier implements PropertyChangeListener {
    @Override
    public void propertyChange(PropertyChangeEvent event) {
        throw new RuntimeException("Not implemented yet");
    }
}
