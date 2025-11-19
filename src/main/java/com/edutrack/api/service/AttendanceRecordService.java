package com.edutrack.api.service;

import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.edutrack.api.dao.AttendanceRecordDao;
import com.edutrack.api.entity.AttendanceRecord;

@Service
public class AttendanceRecordService {
	@Autowired
	private AttendanceRecordDao dao;

	public List<AttendanceRecord> getAllAttendanceRecords() {
		List<AttendanceRecord> records = dao.getAllAttendanceRecords();
		List<AttendanceRecord> distinctAttendanceList = records.stream()
				.collect(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(AttendanceRecord::getId)))).stream()
				.collect(Collectors.toList());
		return distinctAttendanceList;
	}

	public List<AttendanceRecord> getAllAttendanceRecords(String date, long subjectId) {
		List<AttendanceRecord> records = dao.getAllAttendanceRecords(date, subjectId);
		List<AttendanceRecord> distinctAttendanceList = records.stream()
				.collect(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(AttendanceRecord::getId)))).stream()
				.collect(Collectors.toList());
		return distinctAttendanceList;
	}

	public AttendanceRecord saveAttendance(AttendanceRecord attendanceRecord) {
		String id = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new java.util.Date());
		attendanceRecord.setId(id);
		return dao.saveAttendance(attendanceRecord);
	}

	// New
	public List<AttendanceRecord> getByStudentId(Long studentId) {
		return dao.getByStudentId(studentId);
	}

	// New
	public List<AttendanceRecord> getBySubjectAndRange(Long subjectId, String from, String to) {
		return dao.getBySubjectAndRange(subjectId, from, to);
	}
}
