package com.in2it.cats.adapter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConnectionStatus {

	private long totalConnection;
	private long live;
	private long error;
	private long paused;
	private long notStarted;
	
	public static class StatusCount {
	    private String name;
	    private long count;

	    public String getName() {
	        return name;
	    }

	    public void setName(String name) {
	        this.name = name;
	    }

	    public long getCount() {
	        return count;
	    }

	    public void setCount(long count) {
	        this.count = count;
	    }
	}

}
