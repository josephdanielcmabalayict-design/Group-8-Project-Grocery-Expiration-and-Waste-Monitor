abstract class Report {//the template for reports
    
    public final void displayReport() {

        if (!hasData()) {
            System.out.println("\n" + getEmptyMessage());
            return;
        }

        System.out.println("\n============= " + getTitle() + " =============");
        printBody();
    }

    protected abstract String getTitle();

    protected abstract void printBody();

    protected boolean hasData() {
        return true;
    }

    protected String getEmptyMessage() {
        return "No data available for this report.";
    }
}
