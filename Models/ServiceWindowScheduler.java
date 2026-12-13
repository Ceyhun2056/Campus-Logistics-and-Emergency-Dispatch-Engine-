package Models;

public class ServiceWindowScheduler {
    ServiceWindow[] serviceWindows;
    
    public ServiceWindowScheduler(ServiceWindow[] serviceWindows) {
        validateWindows(serviceWindows);
        this.serviceWindows = serviceWindows;
    }

    public ServiceWindow[] getServiceWindows() {
        return this.serviceWindows;
    }

    //Checking for null windows and duplicate IDs
    private void validateWindows(ServiceWindow[] serviceWindows) {
        if (serviceWindows == null) {
            throw new IllegalArgumentException("Service windows array cannot be null.");
        }

        for (int i = 0; i < serviceWindows.length; i++) {
            if (serviceWindows[i] == null) {
                throw new IllegalArgumentException("Service window cannot be null.");
            }
        }

        // Check for duplicate IDs
        for (int i = 0; i < serviceWindows.length; i++) {
            for (int j = i + 1; j < serviceWindows.length; j++) {
                if (serviceWindows[i].getId().equals(serviceWindows[j].getId())) {
                    throw new IllegalArgumentException(
                        "Duplicate service window ID: " + serviceWindows[i].getId()
                    );
                }
            }
        }
    }

    //Insertion sort by end time
    public void insertionSort(ServiceWindow[] serviceWindows) {
        validateWindows(serviceWindows);
        this.serviceWindows = serviceWindows;
        for (int i = 1; i < this.serviceWindows.length; i++) {
            ServiceWindow key = this.serviceWindows[i];
            int j = i - 1;
            //move greater elements to the right
            while (j >= 0 && this.serviceWindows[j].getEndTime() > key.getEndTime()) {
                this.serviceWindows[j + 1] = this.serviceWindows[j];
                j = j - 1;
            }
            this.serviceWindows[j + 1] = key;
        }
    }

    public ServiceWindow[] selectServiceWindows() {
        if (this.serviceWindows == null || this.serviceWindows.length == 0) {
            return new ServiceWindow[0];
        }
        insertionSort(this.serviceWindows);
        // Select service windows greedily
        ServiceWindow[] selectedWindows = new ServiceWindow[this.serviceWindows.length];
        int count = 0;
        selectedWindows[count] = this.serviceWindows[0];
        count=count+1;
        for (int i = 1; i < this.serviceWindows.length; i++) {
            //If the current service window starts at or after the last selected window ends, select it
            if (this.serviceWindows[i].getStartTime() >= selectedWindows[count - 1].getEndTime()) {
                selectedWindows[count++] = this.serviceWindows[i];
            }
        }
        ServiceWindow[] result = new ServiceWindow[count];
        System.arraycopy(selectedWindows, 0, result, 0, count);
        return result;
    }
}